package ru.spbgut.ib2514.elibrary.analysis;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.spbgut.ib2514.elibrary.model.AuthorStatistics;
import ru.spbgut.ib2514.elibrary.model.Publication;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Тесты расчёта сводной статистики автора.
 */
class AuthorStatisticsCalculatorTest {

    private final AuthorStatisticsCalculator calculator = new AuthorStatisticsCalculator();

    @Test
    @DisplayName("Статистика считается по списку публикаций")
    void shouldCalculateStatistics() {
        AuthorStatistics statistics = calculator.calculate("1001", "Иванов Иван Иванович", publications());

        assertEquals("1001", statistics.authorId());
        assertEquals("Иванов Иван Иванович", statistics.authorName());
        assertEquals(4, statistics.publicationCount());
        assertEquals(2, statistics.zeroCitedCount());
        assertEquals(2, statistics.hirschIndex());
        assertEquals(8, statistics.totalCitations());
        assertEquals(5, statistics.maxCitations());
    }

    @Test
    @DisplayName("В список нецитируемых попадают только публикации с нулём цитирований")
    void shouldCollectOnlyZeroCitedPublications() {
        AuthorStatistics statistics = calculator.calculate("1001", "Иванов И.И.", publications());

        assertEquals(2, statistics.zeroCitedPublications().size());
        assertTrue(statistics.zeroCitedPublications().stream()
                .allMatch(Publication::hasNoCitations));
    }

    @Test
    @DisplayName("Пустой список публикаций даёт нулевую статистику")
    void shouldReturnZeroStatisticsForEmptyList() {
        AuthorStatistics statistics = calculator.calculate("1002", "Петров П.П.", List.of());

        assertEquals(0, statistics.publicationCount());
        assertEquals(0, statistics.zeroCitedCount());
        assertEquals(0, statistics.hirschIndex());
        assertEquals(0, statistics.totalCitations());
        assertEquals(0, statistics.maxCitations());
        assertTrue(statistics.zeroCitedPublications().isEmpty());
    }

    private List<Publication> publications() {
        return List.of(
                new Publication(1L, "Работа 1", "Иванов И.И.", "Вестник связи. 2020.", 5),
                new Publication(2L, "Работа 2", "Иванов И.И.", "Труды конференции. 2021.", 3),
                new Publication(3L, "Работа 3", "Иванов И.И.", "Вопросы безопасности. 2022.", 0),
                new Publication(4L, "Работа 4", "Иванов И.И.", "Санкт-Петербург, 2023.", 0));
    }
}
