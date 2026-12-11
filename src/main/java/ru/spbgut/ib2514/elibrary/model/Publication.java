package ru.spbgut.ib2514.elibrary.model;

/**
 * Одна публикация автора, извлечённая из HTML-страницы eLibrary.
 *
 * @param id            внутренний идентификатор публикации на eLibrary
 * @param title         название публикации
 * @param authors       строка с авторами в том виде, как её приводит eLibrary
 * @param source        наименование и место публикации (журнал, сборник, год, страницы)
 * @param citationCount количество цитирований публикации в РИНЦ
 */
public record Publication(
        long id,
        String title,
        String authors,
        String source,
        int citationCount) {

    /**
     * Проверяет, что публикация не имеет цитирований.
     *
     * @return {@code true}, если число цитирований равно нулю
     */
    public boolean hasNoCitations() {
        return citationCount == 0;
    }
}
