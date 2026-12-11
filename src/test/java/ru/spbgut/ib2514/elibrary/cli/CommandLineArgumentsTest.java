package ru.spbgut.ib2514.elibrary.cli;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.spbgut.ib2514.elibrary.exception.AnalyzerException;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Тесты разбора параметров командной строки.
 */
class CommandLineArgumentsTest {

    @Test
    @DisplayName("Указываются входной и выходной файлы")
    void shouldParseInputAndOutput() {
        CommandLineArguments arguments = CommandLineArguments.parse(
                new String[]{"--input", "authors.txt", "--output", "report.json"});

        assertEquals(Path.of("authors.txt"), arguments.inputFile());
        assertEquals(Path.of("report.json"), arguments.outputFile());
        assertTrue(!arguments.help());
    }

    @Test
    @DisplayName("Файл результата по умолчанию подставляется автоматически")
    void shouldUseDefaultOutput() {
        CommandLineArguments arguments = CommandLineArguments.parse(new String[]{"--input", "authors.txt"});

        assertEquals(Path.of("authors.txt"), arguments.inputFile());
        assertEquals(Path.of("publication-activity-report.json"), arguments.outputFile());
    }

    @Test
    @DisplayName("Запрос подсказки распознаётся в двух формах")
    void shouldRecogniseHelpOptions() {
        assertTrue(CommandLineArguments.parse(new String[]{"--help"}).help());
        assertTrue(CommandLineArguments.parse(new String[]{"-h"}).help());
    }

    @Test
    @DisplayName("Отсутствие обязательного параметра приводит к ошибке")
    void shouldFailWithoutInput() {
        assertThrows(AnalyzerException.class, () -> CommandLineArguments.parse(new String[]{}));
    }

    @Test
    @DisplayName("Параметр без значения приводит к ошибке")
    void shouldFailWhenValueMissing() {
        assertThrows(AnalyzerException.class,
                () -> CommandLineArguments.parse(new String[]{"--input"}));
    }

    @Test
    @DisplayName("Неизвестный параметр приводит к ошибке")
    void shouldFailOnUnknownOption() {
        AnalyzerException error = assertThrows(AnalyzerException.class,
                () -> CommandLineArguments.parse(new String[]{"--unknown"}));
        assertTrue(error.getMessage().contains("--unknown"));
    }

    @Test
    @DisplayName("Подсказка содержит описание параметров")
    void shouldContainUsageDescription() {
        assertTrue(CommandLineArguments.usage().contains("--input"));
        assertTrue(CommandLineArguments.usage().contains("--output"));
    }
}
