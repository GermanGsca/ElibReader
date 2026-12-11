package ru.spbgut.ib2514.elibrary.input;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ru.spbgut.ib2514.elibrary.exception.AnalyzerException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Чтение файла со списком идентификаторов авторов eLibrary.
 * Файл содержит по одному идентификатору в строке; пустые строки
 * и строки, начинающиеся с символа {@code #}, игнорируются.
 */
public class AuthorIdFileReader {

    private static final Logger LOG = LogManager.getLogger(AuthorIdFileReader.class);

    private static final Pattern AUTHOR_ID_PATTERN = Pattern.compile("\\d{1,12}");
    private static final String COMMENT_PREFIX = "#";

    /**
     * Читает и проверяет идентификаторы авторов из указанного файла.
     *
     * @param file путь к файлу с идентификаторами
     * @return список уникальных идентификаторов в порядке появления в файле
     * @throws AnalyzerException если файл недоступен, пуст или не содержит
     *                           ни одного корректного идентификатора
     */
    public List<String> readAuthorIds(Path file) {
        List<String> rawLines = readLines(file);
        List<String> authorIds = rawLines.stream()
                .map(String::trim)
                .filter(line -> !line.isEmpty())
                .filter(line -> !line.startsWith(COMMENT_PREFIX))
                .filter(this::isValidAuthorId)
                .distinct()
                .toList();
        if (authorIds.isEmpty()) {
            throw new AnalyzerException("Файл " + file + " не содержит ни одного корректного идентификатора автора");
        }
        LOG.info("Из файла {} прочитано идентификаторов авторов: {}", file, authorIds.size());
        return authorIds;
    }

    /**
     * Читает все строки файла в UTF-8.
     *
     * @param file путь к файлу
     * @return строки файла
     * @throws AnalyzerException если файл не существует или не читается
     */
    private List<String> readLines(Path file) {
        if (!Files.isRegularFile(file)) {
            throw new AnalyzerException("Файл с идентификаторами авторов не найден: " + file);
        }
        try {
            return Files.readAllLines(file, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new AnalyzerException("Не удалось прочитать файл с идентификаторами авторов: " + file, e);
        }
    }

    /**
     * Проверяет, что строка является корректным идентификатором автора.
     *
     * @param line проверяемая строка
     * @return {@code true}, если строка состоит только из цифр
     */
    private boolean isValidAuthorId(String line) {
        boolean valid = AUTHOR_ID_PATTERN.matcher(line).matches();
        if (!valid) {
            LOG.warn("Строка '{}' пропущена: идентификатор автора должен состоять из цифр", line);
        }
        return valid;
    }
}
