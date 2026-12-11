package ru.spbgut.ib2514.elibrary.util;

import ru.spbgut.ib2514.elibrary.config.AppConfig;

/**
 * Построение адресов страниц eLibrary. Класс не выполняет ввод-вывод,
 * поэтому его методы легко проверяются модульными тестами.
 */
public final class ElibraryUrls {

    private ElibraryUrls() {
        throw new UnsupportedOperationException("Класс содержит только статические методы");
    }

    /**
     * Возвращает адрес страницы, открывающей сеанс работы с eLibrary.
     *
     * @return абсолютный адрес страницы прогрева сеанса
     */
    public static String warmUpUrl() {
        return AppConfig.BASE_URL + AppConfig.WARM_UP_PATH;
    }

    /**
     * Возвращает адрес страницы со списком публикаций автора.
     *
     * @param authorId   идентификатор автора на eLibrary
     * @param pageNumber номер страницы, начиная с единицы
     * @return абсолютный адрес страницы со списком публикаций
     * @throws IllegalArgumentException если номер страницы меньше единицы
     */
    public static String publicationListUrl(String authorId, int pageNumber) {
        if (pageNumber < 1) {
            throw new IllegalArgumentException("Номер страницы должен быть положительным: " + pageNumber);
        }
        return AppConfig.BASE_URL + AppConfig.PUBLICATION_LIST_PATH
                + "?" + AppConfig.AUTHOR_ID_PARAMETER + "=" + authorId
                + "&" + AppConfig.PAGE_NUMBER_PARAMETER + "=" + pageNumber;
    }
}
