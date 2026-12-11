package ru.spbgut.ib2514.elibrary;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;

/**
 * Загрузка HTML-страниц из каталога тестовых ресурсов.
 */
public final class FixtureLoader {

    private static final String FIXTURE_PATH = "/fixtures/";

    private FixtureLoader() {
        throw new UnsupportedOperationException("Класс содержит только статические методы");
    }

    /**
     * Читает тестовую страницу из ресурсов.
     *
     * @param fileName имя файла в каталоге {@code fixtures}
     * @return содержимое файла в кодировке UTF-8
     */
    public static String load(String fileName) {
        try (InputStream stream = FixtureLoader.class.getResourceAsStream(FIXTURE_PATH + fileName)) {
            if (stream == null) {
                throw new IllegalStateException("Тестовый ресурс не найден: " + FIXTURE_PATH + fileName);
            }
            return new String(stream.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException("Не удалось прочитать тестовый ресурс " + fileName, e);
        }
    }
}
