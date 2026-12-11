package ru.spbgut.ib2514.elibrary.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Тесты построения адресов страниц eLibrary.
 */
class ElibraryUrlsTest {

    @Test
    @DisplayName("Адрес страницы публикаций содержит идентификатор автора и номер страницы")
    void shouldBuildPublicationListUrl() {
        String url = ElibraryUrls.publicationListUrl("100000", 1);

        assertTrue(url.startsWith("https://www.elibrary.ru/author_items.asp?"));
        assertTrue(url.contains("authorid=100000"));
        assertTrue(url.contains("pagenum=1"));
    }

    @Test
    @DisplayName("Номер страницы попадает в адрес без изменений")
    void shouldIncludePageNumber() {
        assertTrue(ElibraryUrls.publicationListUrl("42", 3).endsWith("pagenum=3"));
    }

    @Test
    @DisplayName("Адрес прогрева сеанса указывает на главную страницу eLibrary")
    void shouldBuildWarmUpUrl() {
        assertEquals("https://www.elibrary.ru/defaultx.asp", ElibraryUrls.warmUpUrl());
    }

    @Test
    @DisplayName("Неположительный номер страницы приводит к исключению")
    void shouldRejectInvalidPageNumber() {
        assertThrows(IllegalArgumentException.class,
                () -> ElibraryUrls.publicationListUrl("100000", 0));
    }
}
