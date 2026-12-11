package ru.spbgut.ib2514.elibrary.model;

import java.util.List;

/**
 * Итоговая статистика публикационной активности одного автора.
 *
 * @param authorId               идентификатор автора на eLibrary
 * @param authorName             ФИО автора
 * @param publicationCount       количество учтённых публикаций
 * @param zeroCitedCount         количество публикаций без цитирований
 * @param hirschIndex            индекс Хирша, рассчитанный по числу цитирований
 * @param totalCitations         суммарное число цитирований всех публикаций
 * @param maxCitations           наибольшее число цитирований одной публикации
 * @param zeroCitedPublications  публикации без цитирований с местом их издания
 */
public record AuthorStatistics(
        String authorId,
        String authorName,
        int publicationCount,
        int zeroCitedCount,
        int hirschIndex,
        int totalCitations,
        int maxCitations,
        List<Publication> zeroCitedPublications) {

    /**
     * Возвращает неизменяемую копию списка нецитируемых публикаций.
     *
     * @return публикации без цитирований
     */
    @Override
    public List<Publication> zeroCitedPublications() {
        return List.copyOf(zeroCitedPublications);
    }
}
