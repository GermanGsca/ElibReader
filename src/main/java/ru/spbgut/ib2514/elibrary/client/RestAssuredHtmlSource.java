package ru.spbgut.ib2514.elibrary.client;

import io.restassured.RestAssured;
import io.restassured.config.HttpClientConfig;
import io.restassured.config.RedirectConfig;
import io.restassured.config.RestAssuredConfig;
import io.restassured.http.Cookie;
import io.restassured.response.Response;
import org.apache.http.HttpStatus;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ru.spbgut.ib2514.elibrary.config.AppConfig;
import ru.spbgut.ib2514.elibrary.exception.CaptchaRequiredException;
import ru.spbgut.ib2514.elibrary.exception.ElibraryAccessException;
import ru.spbgut.ib2514.elibrary.util.ElibraryUrls;
import ru.spbgut.ib2514.elibrary.util.HtmlCharsetDecoder;

import java.net.URI;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * Загрузчик HTML-страниц eLibrary на основе библиотеки RestAssured.
 * <p>
 * Сайт выдаёт служебные cookie вместе с ответом 302 на первый запрос и
 * показывает содержимое только в том случае, если эти cookie переданы при
 * переходе по перенаправлению. Поэтому переходы по редиректам выполняются
 * вручную: на каждом шаге накапливаются cookie, а затем повторяется запрос к
 * адресу из заголовка {@code Location}. Дополнительно реализованы повторные
 * попытки при сбоях сети и распознавание служебной страницы ошибки сайта.
 */
public class RestAssuredHtmlSource implements HtmlSource {

    private static final Logger LOG = LogManager.getLogger(RestAssuredHtmlSource.class);

    private static final String ERROR_PAGE_MARKER = "page_error.asp";
    private static final String ACCESS_ERROR_TEXT = "Ошибка в параметрах страницы";
    private static final String CAPTCHA_MARKER = "check_captcha.asp";
    private static final int ERROR_PAGE_MAX_LENGTH = 2_000;
    private static final String LOCATION_HEADER = "Location";
    private static final int SC_PERMANENT_REDIRECT = 308;

    private static final Set<Integer> REDIRECT_STATUSES =
            Set.of(HttpStatus.SC_MOVED_PERMANENTLY, HttpStatus.SC_MOVED_TEMPORARILY,
                    HttpStatus.SC_SEE_OTHER, HttpStatus.SC_TEMPORARY_REDIRECT,
                    SC_PERMANENT_REDIRECT);

    private static final RestAssuredConfig REST_ASSURED_CONFIG = RestAssuredConfig.config()
            .httpClient(HttpClientConfig.httpClientConfig()
                    .setParam("http.connection.timeout", AppConfig.CONNECTION_TIMEOUT_MS)
                    .setParam("http.socket.timeout", AppConfig.REQUEST_TIMEOUT_MS))
            .redirect(RedirectConfig.redirectConfig().followRedirects(false));

    private final Map<String, String> cookies = new LinkedHashMap<>();

    private boolean sessionOpened;

    /**
     * Загружает страницу, при необходимости предварительно открывая сеанс.
     *
     * @param url абсолютный адрес страницы
     * @return HTML-код страницы
     * @throws ElibraryAccessException если страницу получить не удалось
     */
    @Override
    public String load(String url) {
        openSessionIfNeeded();
        return downloadWithRetries(url);
    }

    /**
     * Открывает сеанс работы с eLibrary, получая служебные cookie.
     * Ошибка прогрева не является критичной: сеанс открывается и при
     * обращении к странице публикаций.
     */
    private void openSessionIfNeeded() {
        if (sessionOpened) {
            return;
        }
        sessionOpened = true;
        try {
            executeWithRedirects(ElibraryUrls.warmUpUrl());
            LOG.debug("Сеанс eLibrary открыт, получены cookie: {}", cookies.keySet());
        } catch (Exception e) {
            LOG.warn("Не удалось открыть сеанс eLibrary: {}", e.getMessage());
        }
    }

    /**
     * Выполняет загрузку страницы с повторными попытками.
     *
     * @param url абсолютный адрес страницы
     * @return HTML-код страницы
     * @throws ElibraryAccessException если все попытки завершились ошибкой
     */
    private String downloadWithRetries(String url) {
        ElibraryAccessException lastError = null;
        for (int attempt = 1; attempt <= AppConfig.MAX_ATTEMPTS; attempt++) {
            try {
                return downloadOnce(url);
            } catch (CaptchaRequiredException e) {
                LOG.error("eLibrary требует подтверждения «я не робот»: {}", e.getMessage());
                throw e;
            } catch (ElibraryAccessException e) {
                lastError = e;
                LOG.warn("Попытка {} из {} не удалась для {}: {}",
                        attempt, AppConfig.MAX_ATTEMPTS, url, e.getMessage());
                pauseBeforeRetry(attempt);
            }
        }
        throw lastError;
    }

    /**
     * Выполняет одну попытку загрузки страницы.
     *
     * @param url абсолютный адрес страницы
     * @return HTML-код страницы
     * @throws ElibraryAccessException если сервер вернул ошибку или страницу-заглушку
     */
    private String downloadOnce(String url) {
        Response response = executeWithRedirects(url);
        int statusCode = response.statusCode();
        if (statusCode != HttpStatus.SC_OK) {
            throw new ElibraryAccessException("eLibrary вернул код ответа " + statusCode
                    + " для адреса " + url);
        }
        String html = HtmlCharsetDecoder.decode(readBody(response, url));
        if (html.contains(CAPTCHA_MARKER)) {
            throw new CaptchaRequiredException("eLibrary требует подтверждения «я не робот»:"
                    + " с адреса поступает слишком много запросов, повторите попытку позже");
        }
        if (isErrorPage(html)) {
            throw new ElibraryAccessException("eLibrary вернул страницу ошибки доступа для адреса " + url);
        }
        return html;
    }

    /**
     * Читает тело ответа, преобразуя сбои чтения в исключение приложения.
     *
     * @param response ответ сервера
     * @param url      адрес запроса
     * @return байты тела ответа
     * @throws ElibraryAccessException если тело ответа прочитать не удалось
     */
    private byte[] readBody(Response response, String url) {
        try {
            return response.asByteArray();
        } catch (RuntimeException e) {
            throw new ElibraryAccessException("Не удалось прочитать ответ от " + url, e);
        }
    }

    /**
     * Выполняет запрос, вручную проходя цепочку перенаправлений и
     * передавая полученные cookie на каждом шаге.
     *
     * @param url абсолютный адрес страницы
     * @return ответ сервера на последний запрос цепочки
     */
    private Response executeWithRedirects(String url) {
        String currentUrl = url;
        try {
            Response response = executeRequest(currentUrl);
            for (int hop = 0; hop < AppConfig.MAX_REDIRECTS && isRedirect(response); hop++) {
                String location = response.getHeader(LOCATION_HEADER);
                if (location == null || location.isBlank()) {
                    break;
                }
                currentUrl = resolveLocation(currentUrl, location);
                response = executeRequest(currentUrl);
            }
            return response;
        } catch (ElibraryAccessException e) {
            throw e;
        } catch (RuntimeException e) {
            throw new ElibraryAccessException("Не удалось получить ответ от " + currentUrl, e);
        }
    }

    /**
     * Выполняет HTTP-запрос GET с браузерными заголовками и накопленными cookie.
     *
     * @param url абсолютный адрес страницы
     * @return ответ сервера
     * @throws ElibraryAccessException если запрос не удалось выполнить
     */
    private Response executeRequest(String url) {
        try {
            Response response = RestAssured.given()
                    .config(REST_ASSURED_CONFIG)
                    .header("User-Agent", AppConfig.USER_AGENT)
                    .header("Accept", "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8")
                    .header("Accept-Language", "ru-RU,ru;q=0.9,en;q=0.8")
                    .cookies(cookies)
                    .get(url);
            rememberCookies(response);
            return response;
        } catch (RuntimeException e) {
            throw new ElibraryAccessException("Не удалось выполнить запрос к " + url, e);
        }
    }

    /**
     * Проверяет, является ли ответ перенаправлением.
     *
     * @param response ответ сервера
     * @return {@code true} для кодов 301, 302, 303, 307 и 308
     */
    private boolean isRedirect(Response response) {
        return REDIRECT_STATUSES.contains(response.statusCode())
                && response.getHeader(LOCATION_HEADER) != null;
    }

    /**
     * Определяет абсолютный адрес следующего запроса цепочки.
     *
     * @param currentUrl текущий адрес запроса
     * @param location   значение заголовка {@code Location}
     * @return абсолютный адрес следующего шага
     */
    private String resolveLocation(String currentUrl, String location) {
        return URI.create(currentUrl).resolve(location.trim()).toString();
    }

    /**
     * Проверяет, что полученный HTML является служебной страницей ошибки.
     *
     * @param html код страницы
     * @return {@code true}, если сайт отказал в доступе
     */
    private boolean isErrorPage(String html) {
        return html.contains(ERROR_PAGE_MARKER)
                || (html.contains(ACCESS_ERROR_TEXT) && html.length() < ERROR_PAGE_MAX_LENGTH);
    }

    /**
     * Запоминает cookie, полученные от сервера, для последующих запросов.
     *
     * @param response ответ сервера
     */
    private void rememberCookies(Response response) {
        for (Cookie cookie : response.getDetailedCookies()) {
            cookies.put(cookie.getName(), cookie.getValue());
        }
    }

    /**
     * Выдерживает паузу перед следующей попыткой запроса.
     *
     * @param attempt номер завершившейся попытки
     */
    private void pauseBeforeRetry(int attempt) {
        if (attempt >= AppConfig.MAX_ATTEMPTS) {
            return;
        }
        try {
            Thread.sleep(AppConfig.RETRY_DELAY_MS * attempt);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ElibraryAccessException("Ожидание повторной попытки было прервано", e);
        }
    }
}
