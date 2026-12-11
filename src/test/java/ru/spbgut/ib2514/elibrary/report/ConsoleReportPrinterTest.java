package ru.spbgut.ib2514.elibrary.report;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.spbgut.ib2514.elibrary.model.AnalysisReport;
import ru.spbgut.ib2514.elibrary.model.AuthorStatistics;
import ru.spbgut.ib2514.elibrary.model.FailedAuthor;
import ru.spbgut.ib2514.elibrary.model.Publication;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Тесты вывода отчёта в консоль.
 */
class ConsoleReportPrinterTest {

    @Test
    @DisplayName("В консоль выводятся заголовок и строка автора")
    void shouldPrintHeaderAndAuthorRow() {
        String output = print(sampleReport());

        assertTrue(output.contains("АНАЛИЗ ПУБЛИКАЦИОННОЙ АКТИВНОСТИ"));
        assertTrue(output.contains("Иванов И.И."));
        assertTrue(output.contains("ПУБЛИКАЦИИ БЕЗ ЦИТИРОВАНИЙ"));
    }

    @Test
    @DisplayName("Выводится место публикации для нецитируемой работы")
    void shouldPrintZeroCitedSource() {
        String output = print(sampleReport());

        assertTrue(output.contains("Работа без цитирований"));
        assertTrue(output.contains("Вестник связи. 2023."));
    }

    @Test
    @DisplayName("Ошибки обработки выводятся отдельным блоком")
    void shouldPrintFailures() {
        String output = print(sampleReport());

        assertTrue(output.contains("АВТОРЫ, ОБРАБОТАННЫЕ С ОШИБКОЙ"));
        assertTrue(output.contains("Сайт недоступен"));
    }

    @Test
    @DisplayName("Для автора без нецитируемых работ выводится пояснение")
    void shouldPrintNoteWhenNoZeroCitedPublications() {
        AuthorStatistics statistics = new AuthorStatistics("1002", "Петров П.П.", 0, 0, 0, 0, 0, List.of());
        String output = print(new AnalysisReport("2026-01-01T00:00:00Z", List.of(statistics), List.of()));

        assertTrue(output.contains("Таких публикаций нет"));
    }

    private String print(AnalysisReport report) {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        PrintStream stream = new PrintStream(buffer, true, StandardCharsets.UTF_8);
        new ConsoleReportPrinter(stream).print(report);
        return buffer.toString(StandardCharsets.UTF_8);
    }

    private AnalysisReport sampleReport() {
        Publication zeroCited = new Publication(1L, "Работа без цитирований", "Иванов И.И.",
                "Вестник связи. 2023.", 0);
        AuthorStatistics statistics = new AuthorStatistics("1001", "Иванов И.И.",
                1, 1, 1, 2, 2, List.of(zeroCited));
        return new AnalysisReport("2026-01-01T00:00:00Z", List.of(statistics),
                List.of(new FailedAuthor("2002", "Сайт недоступен")));
    }
}
