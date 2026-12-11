package ru.spbgut.ib2514.elibrary.parser;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import ru.spbgut.ib2514.elibrary.model.AuthorPublicationPage;
import ru.spbgut.ib2514.elibrary.model.Publication;

import java.util.List;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Разбор HTML-страницы eLibrary со списком публикаций автора.
 * Извлекаются ФИО автора, общее число публикаций, а также для каждой
 * публикации: идентификатор, название, авторы, место издания и число цитирований.
 */
public class AuthorPublicationPageParser {

    private static final Logger LOG = LogManager.getLogger(AuthorPublicationPageParser.class);

    private static final Pattern TOTAL_FOUND_PATTERN =
            Pattern.compile("Всего\\s+найдено\\s+(\\d+)\\s+публикаци");
    private static final Pattern PUBLICATION_ID_PATTERN = Pattern.compile("id=(\\d+)");
    private static final Pattern SPACES_PATTERN = Pattern.compile("[\\s\\u00A0]+");
    private static final Pattern NON_DIGITS_PATTERN = Pattern.compile("\\D+");

    private static final String ROW_SELECTOR = "table#restab tr[id^=arw]";
    private static final String TITLE_SELECTOR = "a[href^='/item.asp']";
    private static final String AUTHORS_SELECTOR = "font i";
    private static final String CELL_SELECTOR = "td";
    private static final String TITLE_SUFFIX = " - Список публикаций";

    /**
     * Разбирает страницу со списком публикаций автора.
     *
     * @param authorId идентификатор автора, для которого запрошена страница
     * @param html     HTML-код страницы
     * @return разобранная страница с публикациями
     */
    public AuthorPublicationPage parse(String authorId, String html) {
        Document document = Jsoup.parse(html);
        String authorName = extractAuthorName(document);
        int totalFound = extractTotalFound(document);
        List<Publication> publications = document.select(ROW_SELECTOR).stream()
                .map(this::toPublication)
                .filter(Objects::nonNull)
                .toList();
        LOG.debug("Автор {}: по данным сайта публикаций {}, разобрано на странице {}",
                authorId, totalFound, publications.size());
        return new AuthorPublicationPage(authorId, authorName, Math.max(totalFound, publications.size()),
                publications);
    }

    /**
     * Извлекает ФИО автора из заголовка страницы.
     *
     * @param document разобранный документ
     * @return ФИО автора или пустая строка, если заголовок отсутствует
     */
    private String extractAuthorName(Document document) {
        String pageTitle = document.title().trim();
        int suffixIndex = pageTitle.lastIndexOf(TITLE_SUFFIX);
        return suffixIndex > 0 ? pageTitle.substring(0, suffixIndex).trim() : pageTitle;
    }

    /**
     * Извлекает общее количество публикаций автора.
     *
     * @param document разобранный документ
     * @return заявленное сайтом количество публикаций или ноль
     */
    private int extractTotalFound(Document document) {
        Matcher matcher = TOTAL_FOUND_PATTERN.matcher(document.text());
        if (!matcher.find()) {
            LOG.debug("На странице не найдено общее количество публикаций");
            return 0;
        }
        return Integer.parseInt(matcher.group(1));
    }

    /**
     * Преобразует строку таблицы публикаций в объект публикации.
     *
     * @param row строка таблицы
     * @return публикация или {@code null}, если строка не содержит ссылки на публикацию
     */
    private Publication toPublication(Element row) {
        Element link = row.selectFirst(TITLE_SELECTOR);
        Element cell = link == null ? null : link.closest(CELL_SELECTOR);
        if (cell == null) {
            return null;
        }
        String title = link.text().trim();
        String authors = extractAuthors(cell);
        return new Publication(
                extractPublicationId(link),
                title,
                authors,
                extractSource(cell, title, authors),
                extractCitationCount(row));
    }

    /**
     * Извлекает строку авторов публикации.
     *
     * @param cell ячейка таблицы с описанием публикации
     * @return строка авторов или пустая строка
     */
    private String extractAuthors(Element cell) {
        Element authorsElement = cell.selectFirst(AUTHORS_SELECTOR);
        return authorsElement == null ? "" : authorsElement.text().trim();
    }

    /**
     * Извлекает наименование и место публикации.
     *
     * @param cell    ячейка таблицы с описанием публикации
     * @param title   название публикации
     * @param authors строка авторов публикации
     * @return наименование и место публикации
     */
    private String extractSource(Element cell, String title, String authors) {
        String source = cell.text().replace(title, " ");
        if (!authors.isEmpty()) {
            source = source.replace(authors, " ");
        }
        return SPACES_PATTERN.matcher(source).replaceAll(" ").trim();
    }

    /**
     * Извлекает число цитирований публикации.
     *
     * @param row строка таблицы
     * @return число цитирований или ноль, если значение не указано
     */
    private int extractCitationCount(Element row) {
        Elements cells = row.select(CELL_SELECTOR);
        if (cells.isEmpty()) {
            return 0;
        }
        String digits = NON_DIGITS_PATTERN.matcher(cells.last().text()).replaceAll("");
        if (digits.isEmpty()) {
            return 0;
        }
        return Integer.parseInt(digits);
    }

    /**
     * Извлекает идентификатор публикации из адреса страницы публикации.
     *
     * @param link ссылка на страницу публикации
     * @return идентификатор публикации или ноль, если он не найден
     */
    private long extractPublicationId(Element link) {
        Matcher matcher = PUBLICATION_ID_PATTERN.matcher(link.attr("href"));
        if (!matcher.find()) {
            LOG.warn("Не удалось определить идентификатор публикации: {}", link.attr("href"));
            return 0L;
        }
        return Long.parseLong(matcher.group(1));
    }
}
