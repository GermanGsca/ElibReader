package ru.spbgut.ib2514.elibrary.analysis;

import ru.spbgut.ib2514.elibrary.model.AuthorStatistics;
import ru.spbgut.ib2514.elibrary.model.Publication;

import java.util.Comparator;
import java.util.List;

/**
 * Расчёт сводной статистики публикационной активности автора
 * по подготовленному списку публикаций.
 */
public class AuthorStatisticsCalculator {

    /**
     * Формирует статистику автора.
     *
     * @param authorId     идентификатор автора
     * @param authorName   ФИО автора
     * @param publications публикации автора
     * @return статистика публикационной активности
     */
    public AuthorStatistics calculate(String authorId, String authorName, List<Publication> publications) {
        List<Publication> zeroCited = publications.stream()
                .filter(Publication::hasNoCitations)
                .sorted(Comparator.comparingLong(Publication::id))
                .toList();
        return new AuthorStatistics(
                authorId,
                authorName,
                publications.size(),
                zeroCited.size(),
                HirschIndexCalculator.calculate(toCitationCounts(publications)),
                sumCitations(publications),
                maxCitations(publications),
                zeroCited);
    }

    /**
     * Возвращает список чисел цитирования всех публикаций.
     *
     * @param publications публикации автора
     * @return числа цитирования публикаций
     */
    private List<Integer> toCitationCounts(List<Publication> publications) {
        return publications.stream()
                .map(Publication::citationCount)
                .toList();
    }

    /**
     * Вычисляет суммарное число цитирований.
     *
     * @param publications публикации автора
     * @return сумма цитирований
     */
    private int sumCitations(List<Publication> publications) {
        return publications.stream()
                .mapToInt(Publication::citationCount)
                .sum();
    }

    /**
     * Находит наибольшее число цитирований одной публикации.
     *
     * @param publications публикации автора
     * @return максимальное число цитирований или ноль
     */
    private int maxCitations(List<Publication> publications) {
        return publications.stream()
                .mapToInt(Publication::citationCount)
                .max()
                .orElse(0);
    }
}
