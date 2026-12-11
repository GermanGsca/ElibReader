package ru.spbgut.ib2514.elibrary.model;

import java.util.List;

/**
 * Результат разбора одной HTML-страницы со списком публикаций автора.
 *
 * @param authorId      идентификатор автора, для которого запрошена страница
 * @param authorName    ФИО автора, взятое из заголовка страницы
 * @param totalFound    общее число публикаций автора по данным eLibrary
 * @param publications  публикации, найденные на данной странице
 */
public record AuthorPublicationPage(
        String authorId,
        String authorName,
        int totalFound,
        List<Publication> publications) {

    /**
     * Возвращает неизменяемую копию списка публикаций.
     *
     * @return список публикаций страницы
     */
    @Override
    public List<Publication> publications() {
        return List.copyOf(publications);
    }
}
