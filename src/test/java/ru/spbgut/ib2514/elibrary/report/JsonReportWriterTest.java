package ru.spbgut.ib2514.elibrary.report;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import ru.spbgut.ib2514.elibrary.model.AnalysisReport;
import ru.spbgut.ib2514.elibrary.model.AuthorStatistics;
import ru.spbgut.ib2514.elibrary.model.FailedAuthor;
import ru.spbgut.ib2514.elibrary.model.Publication;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Тесты записи единого выходного файла отчёта.
 */
class JsonReportWriterTest {

    private final JsonReportWriter writer = new JsonReportWriter();

    @Test
    @DisplayName("Отчёт записывается в файл в формате JSON")
    void shouldWriteReportToFile(@TempDir Path directory) throws IOException {
        Path output = directory.resolve("nested/report.json");

        Path written = writer.write(sampleReport(), output);

        assertTrue(Files.exists(written));
        String json = Files.readString(written, StandardCharsets.UTF_8);
        assertTrue(json.contains("\"authorId\" : \"1001\""));
        assertTrue(json.contains("Иванов Иван Иванович"));
        assertTrue(json.contains("\"hirschIndex\" : 1"));
    }

    @Test
    @DisplayName("В файл попадают сведения об ошибках и нецитируемые публикации")
    void shouldWriteFailuresAndZeroCitedPublications(@TempDir Path directory) throws IOException {
        Path written = writer.write(sampleReport(), directory.resolve("report.json"));

        String json = Files.readString(written, StandardCharsets.UTF_8);
        assertTrue(json.contains("zeroCitedPublications"));
        assertTrue(json.contains("Сайт недоступен"));
        assertEquals(1, countOccurrences(json, "\"authorId\" : \"2002\""));
    }

    private int countOccurrences(String text, String fragment) {
        int count = 0;
        int position = text.indexOf(fragment);
        while (position >= 0) {
            count++;
            position = text.indexOf(fragment, position + fragment.length());
        }
        return count;
    }

    private AnalysisReport sampleReport() {
        Publication zeroCited = new Publication(1L, "Работа без цитирований", "Иванов И.И.",
                "Вестник связи. 2023.", 0);
        AuthorStatistics statistics = new AuthorStatistics("1001", "Иванов Иван Иванович",
                1, 1, 1, 2, 2, List.of(zeroCited));
        return new AnalysisReport("2026-01-01T00:00:00Z", List.of(statistics),
                List.of(new FailedAuthor("2002", "Сайт недоступен")));
    }
}
