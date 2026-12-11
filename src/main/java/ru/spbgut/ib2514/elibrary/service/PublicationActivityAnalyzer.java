package ru.spbgut.ib2514.elibrary.service;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ru.spbgut.ib2514.elibrary.analysis.AuthorStatisticsCalculator;
import ru.spbgut.ib2514.elibrary.client.ElibraryPublicationClient;
import ru.spbgut.ib2514.elibrary.client.RestAssuredHtmlSource;
import ru.spbgut.ib2514.elibrary.config.AppConfig;
import ru.spbgut.ib2514.elibrary.exception.AnalyzerException;
import ru.spbgut.ib2514.elibrary.input.AuthorIdFileReader;
import ru.spbgut.ib2514.elibrary.model.AnalysisReport;
import ru.spbgut.ib2514.elibrary.model.AuthorPublicationPage;
import ru.spbgut.ib2514.elibrary.model.AuthorStatistics;
import ru.spbgut.ib2514.elibrary.model.FailedAuthor;
import ru.spbgut.ib2514.elibrary.model.Publication;
import ru.spbgut.ib2514.elibrary.parser.AuthorPublicationPageParser;

import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Оркестратор анализа: читает идентификаторы авторов, загружает страницы
 * eLibrary, разбирает их, рассчитывает статистику и формирует единый отчёт.
 */
public class PublicationActivityAnalyzer {

    private static final Logger LOG = LogManager.getLogger(PublicationActivityAnalyzer.class);

    private static final int FIRST_PAGE = 1;

    private final AuthorIdFileReader authorIdFileReader;
    private final ElibraryPublicationClient publicationClient;
    private final AuthorPublicationPageParser pageParser;
    private final AuthorStatisticsCalculator statisticsCalculator;

    /**
     * Создаёт анализатор с настройками по умолчанию: реальный сетевой клиент
     * RestAssured, парсер страниц eLibrary и калькулятор статистики.
     */
    public PublicationActivityAnalyzer() {
        this(new AuthorIdFileReader(),
                new ElibraryPublicationClient(new RestAssuredHtmlSource()),
                new AuthorPublicationPageParser(),
                new AuthorStatisticsCalculator());
    }

    /**
     * Создаёт анализатор с заданными зависимостями.
     *
     * @param authorIdFileReader    читатель файла с идентификаторами авторов
     * @param publicationClient     клиент страниц eLibrary
     * @param pageParser            парсер страниц со списком публикаций
     * @param statisticsCalculator  калькулятор статистики автора
     */
    public PublicationActivityAnalyzer(AuthorIdFileReader authorIdFileReader,
                                       ElibraryPublicationClient publicationClient,
                                       AuthorPublicationPageParser pageParser,
                                       AuthorStatisticsCalculator statisticsCalculator) {
        this.authorIdFileReader = Objects.requireNonNull(authorIdFileReader);
        this.publicationClient = Objects.requireNonNull(publicationClient);
        this.pageParser = Objects.requireNonNull(pageParser);
        this.statisticsCalculator = Objects.requireNonNull(statisticsCalculator);
    }

    /**
     * Выполняет анализ публикационной активности всех авторов из файла.
     * Ошибка по одному автору не прерывает обработку остальных.
     *
     * @param authorIdFile путь к файлу с идентификаторами авторов
     * @return единый отчёт по всем запрошенным авторам
     * @throws AnalyzerException если файл не читается или не содержит идентификаторов
     */
    public AnalysisReport analyze(Path authorIdFile) {
        List<String> authorIds = authorIdFileReader.readAuthorIds(authorIdFile);
        List<AuthorStatistics> statistics = new ArrayList<>();
        List<FailedAuthor> failures = new ArrayList<>();
        for (String authorId : authorIds) {
            collectAuthorStatistics(authorId, statistics, failures);
        }
        LOG.info("Анализ завершён: обработано авторов {}, ошибок {}", statistics.size(), failures.size());
        return new AnalysisReport(Instant.now().toString(), statistics, failures);
    }

    /**
     * Обрабатывает одного автора и складывает результат либо ошибку в общие списки.
     *
     * @param authorId   идентификатор автора
     * @param statistics список для успешных результатов
     * @param failures   список для ошибок
     */
    private void collectAuthorStatistics(String authorId,
                                         List<AuthorStatistics> statistics,
                                         List<FailedAuthor> failures) {
        try {
            statistics.add(analyzeAuthor(authorId));
        } catch (AnalyzerException e) {
            LOG.error("Автор {} не обработан: {}", authorId, e.getMessage());
            failures.add(new FailedAuthor(authorId, e.getMessage()));
        } catch (Exception e) {
            LOG.error("Непредвиденная ошибка при обработке автора {}", authorId, e);
            failures.add(new FailedAuthor(authorId, "Непредвиденная ошибка: " + e.getMessage()));
        }
    }

    /**
     * Собирает статистику одного автора по всем страницам его публикаций.
     *
     * @param authorId идентификатор автора
     * @return статистика публикационной активности автора
     */
    private AuthorStatistics analyzeAuthor(String authorId) {
        AuthorPublicationPage firstPage = parsePage(authorId, FIRST_PAGE);
        List<Publication> publications = new ArrayList<>(firstPage.publications());
        publications.addAll(loadRemainingPages(authorId, firstPage.totalFound(), publications.size()));
        AuthorStatistics statistics = statisticsCalculator.calculate(
                authorId, firstPage.authorName(), distinctById(publications));
        LOG.info("Автор {} — {}: публикаций {}, без цитирований {}, индекс Хирша {}",
                authorId, statistics.authorName(), statistics.publicationCount(),
                statistics.zeroCitedCount(), statistics.hirschIndex());
        return statistics;
    }

    /**
     * Догружает оставшиеся страницы публикаций, если они есть у автора.
     *
     * @param authorId     идентификатор автора
     * @param totalFound   заявленное сайтом число публикаций
     * @param alreadyLoaded количество уже полученных публикаций
     * @return публикации с дополнительных страниц
     */
    private List<Publication> loadRemainingPages(String authorId, int totalFound, int alreadyLoaded) {
        List<Publication> publications = new ArrayList<>();
        int loaded = alreadyLoaded;
        int pageNumber = FIRST_PAGE;
        while (loaded < totalFound && pageNumber < AppConfig.MAX_PAGES_PER_AUTHOR) {
            pageNumber++;
            List<Publication> pageItems = parsePage(authorId, pageNumber).publications();
            if (pageItems.isEmpty()) {
                LOG.debug("Автор {}: страница {} не содержит публикаций, обход остановлен",
                        authorId, pageNumber);
                break;
            }
            publications.addAll(pageItems);
            loaded += pageItems.size();
        }
        return publications;
    }

    /**
     * Загружает и разбирает одну страницу со списком публикаций.
     *
     * @param authorId   идентификатор автора
     * @param pageNumber номер страницы
     * @return разобранная страница
     */
    private AuthorPublicationPage parsePage(String authorId, int pageNumber) {
        String html = publicationClient.fetchPublicationListPage(authorId, pageNumber);
        return pageParser.parse(authorId, html);
    }

    /**
     * Удаляет повторяющиеся публикации, сохраняя порядок появления.
     *
     * @param publications исходный список публикаций
     * @return список без повторов идентификаторов
     */
    private List<Publication> distinctById(List<Publication> publications) {
        Map<Long, Publication> unique = publications.stream()
                .collect(LinkedHashMap::new,
                        (map, publication) -> map.putIfAbsent(publication.id(), publication),
                        Map::putAll);
        return List.copyOf(unique.values());
    }
}
