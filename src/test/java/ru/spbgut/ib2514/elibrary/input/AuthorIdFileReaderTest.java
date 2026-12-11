package ru.spbgut.ib2514.elibrary.input;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import ru.spbgut.ib2514.elibrary.exception.AnalyzerException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Тесты чтения файла со списком идентификаторов авторов.
 */
class AuthorIdFileReaderTest {

    private final AuthorIdFileReader reader = new AuthorIdFileReader();

    @Test
    @DisplayName("Комментарии, пустые строки и повторы игнорируются")
    void shouldSkipCommentsBlankLinesAndDuplicates(@TempDir Path directory) throws IOException {
        Path file = directory.resolve("authors.txt");
        Files.writeString(file, "# список авторов\n\n100000\n  400000  \n100000\n",
                StandardCharsets.UTF_8);

        assertEquals(List.of("100000", "400000"), reader.readAuthorIds(file));
    }

    @Test
    @DisplayName("Строки с некорректным идентификатором пропускаются")
    void shouldSkipInvalidIdentifiers(@TempDir Path directory) throws IOException {
        Path file = directory.resolve("authors.txt");
        Files.writeString(file, "100000\nabcdef\n12-34\n600000\n", StandardCharsets.UTF_8);

        assertEquals(List.of("100000", "600000"), reader.readAuthorIds(file));
    }

    @Test
    @DisplayName("Отсутствующий файл приводит к понятной ошибке")
    void shouldFailWhenFileMissing(@TempDir Path directory) {
        Path missing = directory.resolve("missing.txt");

        AnalyzerException error = assertThrows(AnalyzerException.class,
                () -> reader.readAuthorIds(missing));
        assertEquals("Файл с идентификаторами авторов не найден: " + missing, error.getMessage());
    }

    @Test
    @DisplayName("Файл без корректных идентификаторов приводит к ошибке")
    void shouldFailWhenNoValidIdentifiers(@TempDir Path directory) throws IOException {
        Path file = directory.resolve("authors.txt");
        Files.writeString(file, "# только комментарий\n\n", StandardCharsets.UTF_8);

        assertThrows(AnalyzerException.class, () -> reader.readAuthorIds(file));
    }
}
