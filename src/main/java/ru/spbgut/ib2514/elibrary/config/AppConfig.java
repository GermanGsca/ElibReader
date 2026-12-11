package ru.spbgut.ib2514.elibrary.config;

/**
 * Единая точка хранения настроек приложения: адреса сайта eLibrary,
 * параметры сетевых запросов и ограничения обхода страниц.
 */
public final class AppConfig {

    /** Базовый адрес сайта eLibrary. */
    public static final String BASE_URL = "https://www.elibrary.ru";

    /** Страница, обращение к которой открывает сеанс и выдаёт служебные cookie. */
    public static final String WARM_UP_PATH = "/defaultx.asp";

    /** Страница со списком публикаций автора. */
    public static final String PUBLICATION_LIST_PATH = "/author_items.asp";

    /** Имя параметра запроса, задающего идентификатор автора. */
    public static final String AUTHOR_ID_PARAMETER = "authorid";

    /** Имя параметра запроса, задающего номер страницы со списком публикаций. */
    public static final String PAGE_NUMBER_PARAMETER = "pagenum";

    /** Значение заголовка User-Agent, имитирующее обычный браузер. */
    public static final String USER_AGENT = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) "
            + "AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36";

    /** Тайм-аут установки соединения, миллисекунды. */
    public static final int CONNECTION_TIMEOUT_MS = 30_000;

    /** Тайм-аут ожидания ответа, миллисекунды. */
    public static final int REQUEST_TIMEOUT_MS = 60_000;

    /** Количество попыток выполнения одного запроса. */
    public static final int MAX_ATTEMPTS = 3;

    /** Пауза между попытками выполнения запроса, миллисекунды. */
    public static final long RETRY_DELAY_MS = 2_000L;

    /** Предельное количество страниц списка публикаций для одного автора. */
    public static final int MAX_PAGES_PER_AUTHOR = 20;

    /** Предельное количество перенаправлений при загрузке одной страницы. */
    public static final int MAX_REDIRECTS = 5;

    /** Файл, в который по умолчанию записывается результат анализа. */
    public static final String DEFAULT_OUTPUT_FILE = "publication-activity-report.json";

    private AppConfig() {
        throw new UnsupportedOperationException("Класс содержит только константы");
    }
}
