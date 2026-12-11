package ru.spbgut.ib2514.elibrary.model;

/**
 * Сведения об авторе, данные которого получить не удалось.
 *
 * @param authorId идентификатор автора, обработанный с ошибкой
 * @param reason   краткое описание причины ошибки
 */
public record FailedAuthor(String authorId, String reason) {
}
