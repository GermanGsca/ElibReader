package ru.spbgut.ib2514.elibrary.client;

/**
 * Источник HTML-страниц. Абстракция позволяет подменять реальный
 * сетевой клиент заранее сохранёнными страницами при модульном тестировании.
 */
@FunctionalInterface
public interface HtmlSource {

    /**
     * Загружает страницу по указанному адресу.
     *
     * @param url абсолютный адрес страницы
     * @return HTML-код страницы
     */
    String load(String url);
}
