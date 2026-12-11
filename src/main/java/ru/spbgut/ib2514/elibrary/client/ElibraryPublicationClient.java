package ru.spbgut.ib2514.elibrary.client;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ru.spbgut.ib2514.elibrary.util.ElibraryUrls;

import java.util.Objects;

/**
 * Клиент страниц со списком публикаций автора. Формирует адрес запроса
 * и делегирует загрузку источнику HTML-страниц.
 */
public class ElibraryPublicationClient {

    private static final Logger LOG = LogManager.getLogger(ElibraryPublicationClient.class);

    private final HtmlSource htmlSource;

    /**
     * Создаёт клиент с указанным источником HTML-страниц.
     *
     * @param htmlSource источник страниц, например {@link RestAssuredHtmlSource}
     * @throws NullPointerException если источник не задан
     */
    public ElibraryPublicationClient(HtmlSource htmlSource) {
        this.htmlSource = Objects.requireNonNull(htmlSource, "Источник HTML-страниц обязателен");
    }

    /**
     * Загружает HTML-страницу со списком публикаций автора.
     *
     * @param authorId   идентификатор автора на eLibrary
     * @param pageNumber номер страницы, начиная с единицы
     * @return HTML-код страницы
     */
    public String fetchPublicationListPage(String authorId, int pageNumber) {
        String url = ElibraryUrls.publicationListUrl(authorId, pageNumber);
        LOG.debug("Запрос страницы публикаций: {}", url);
        return htmlSource.load(url);
    }
}
