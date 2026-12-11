package ru.spbgut.ib2514.elibrary.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import ru.spbgut.ib2514.elibrary.FixtureLoader;
import ru.spbgut.ib2514.elibrary.analysis.AuthorStatisticsCalculator;
import ru.spbgut.ib2514.elibrary.client.ElibraryPublicationClient;
import ru.spbgut.ib2514.elibrary.client.HtmlSource;
import ru.spbgut.ib2514.elibrary.exception.AnalyzerException;
import ru.spbgut.ib2514.elibrary.exception.ElibraryAccessException;
import ru.spbgut.ib2514.elibrary.input.AuthorIdFileReader;
import ru.spbgut.ib2514.elibrary.model.AnalysisReport;
import ru.spbgut.ib2514.elibrary.parser.AuthorPublicationPageParser;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Тесты оркестратора анализа с подменой сетевого источника страниц.
 */
class PublicationActivityAnalyzerTest {

    private static final String SMALL_PAGE = FixtureLoader.load("author_small.html");

    @Test
    @DisplayName("Статистика автора считается по одной странице публикаций")
    void shouldAnalyzeSinglePageAuthor(@TempDir Path directory) throws IOException {
        Path authorFile = writeAuthors(directory, "1001\n");
        PublicationActivityAnalyzer analyzer = createAnalyzer(url -> SMALL_PAGE);

        AnalysisReport report = analyzer.analyze(authorFile);

        assertEquals(1, report.authors().size());
        assertEquals("Иванов Иван Иванович", report.authors().get(0).authorName());
        assertEquals(4, report.authors().get(0).publicationCount());
        assertEquals(2, report.authors().get(0).zeroCitedCount());
        assertEquals(2, report.authors().get(0).hirschIndex());
        assertTrue(report.failures().isEmpty());
    }

    @Test
    @DisplayName("При совпадении числа публикаций вторая страница не запрашивается")
    void shouldNotRequestSecondPageWhenAllLoaded(@TempDir Path directory) throws IOException {
        Path authorFile = writeAuthors(directory, "1001\n");
        AtomicInteger requests = new AtomicInteger();
        PublicationActivityAnalyzer analyzer = createAnalyzer(url -> {
            requests.incrementAndGet();
            return SMALL_PAGE;
        });

        analyzer.analyze(authorFile);

        assertEquals(1, requests.get());
    }

    @Test
    @DisplayName("Загрузка второй страницы прекращается, если она пуста")
    void shouldStopPaginationOnEmptyPage(@TempDir Path directory) throws IOException {
        Path authorFile = writeAuthors(directory, "1001\n");
        String firstPage = SMALL_PAGE.replace(">4</font>", ">8</font>");
        PublicationActivityAnalyzer analyzer = createAnalyzer(
                url -> url.contains("pagenum=1") ? firstPage : FixtureLoader.load("author_empty.html"));

        AnalysisReport report = analyzer.analyze(authorFile);

        assertEquals(4, report.authors().get(0).publicationCount());
    }

    @Test
    @DisplayName("Ошибка доступа по автору попадает в перечень ошибок")
    void shouldCollectFailureWithoutAborting(@TempDir Path directory) throws IOException {
        Path authorFile = writeAuthors(directory, "1001\n");
        PublicationActivityAnalyzer analyzer = createAnalyzer(url -> {
            throw new ElibraryAccessException("Сайт недоступен");
        });

        AnalysisReport report = analyzer.analyze(authorFile);

        assertTrue(report.authors().isEmpty());
        assertEquals(1, report.failures().size());
        assertEquals("1001", report.failures().get(0).authorId());
        assertEquals("Сайт недоступен", report.failures().get(0).reason());
        assertTrue(report.isEmpty());
    }

    @Test
    @DisplayName("Ошибка по одному автору не мешает обработке остальных")
    void shouldContinueAfterSingleAuthorFailure(@TempDir Path directory) throws IOException {
        Path authorFile = writeAuthors(directory, "1001\n2002\n");
        PublicationActivityAnalyzer analyzer = createAnalyzer(url -> {
            if (url.contains("authorid=2002")) {
                throw new ElibraryAccessException("Автор не найден");
            }
            return SMALL_PAGE;
        });

        AnalysisReport report = analyzer.analyze(authorFile);

        assertEquals(1, report.authors().size());
        assertEquals("1001", report.authors().get(0).authorId());
        assertEquals(1, report.failures().size());
        assertEquals("2002", report.failures().get(0).authorId());
    }

    @Test
    @DisplayName("Отсутствие файла с идентификаторами приводит к ошибке")
    void shouldFailWhenAuthorFileMissing(@TempDir Path directory) {
        PublicationActivityAnalyzer analyzer = createAnalyzer(url -> SMALL_PAGE);

        assertThrows(AnalyzerException.class,
                () -> analyzer.analyze(directory.resolve("missing.txt")));
    }

    private PublicationActivityAnalyzer createAnalyzer(Function<String, String> responder) {
        HtmlSource htmlSource = responder::apply;
        return new PublicationActivityAnalyzer(new AuthorIdFileReader(),
                new ElibraryPublicationClient(htmlSource),
                new AuthorPublicationPageParser(),
                new AuthorStatisticsCalculator());
    }

    private Path writeAuthors(Path directory, String content) throws IOException {
        Path file = directory.resolve("authors.txt");
        Files.writeString(file, content, StandardCharsets.UTF_8);
        return file;
    }
}
