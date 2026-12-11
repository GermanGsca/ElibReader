package ru.spbgut.ib2514.elibrary.report;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ru.spbgut.ib2514.elibrary.exception.AnalyzerException;
import ru.spbgut.ib2514.elibrary.model.AnalysisReport;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Запись единого выходного файла отчёта в формате JSON.
 * Формат выбран потому, что он допускает вложенные структуры
 * (перечень нецитируемых публикаций внутри записи автора).
 */
public class JsonReportWriter {

    private static final Logger LOG = LogManager.getLogger(JsonReportWriter.class);

    private final ObjectMapper objectMapper = new ObjectMapper()
            .enable(SerializationFeature.INDENT_OUTPUT);

    /**
     * Сохраняет отчёт в файл, создавая при необходимости родительский каталог.
     *
     * @param report     отчёт по всем авторам
     * @param outputFile путь к итоговому файлу
     * @return абсолютный путь к записанному файлу
     * @throws AnalyzerException если файл записать не удалось
     */
    public Path write(AnalysisReport report, Path outputFile) {
        Path absolutePath = outputFile.toAbsolutePath();
        try {
            Files.createDirectories(absolutePath.getParent());
            objectMapper.writeValue(absolutePath.toFile(), report);
        } catch (IOException e) {
            throw new AnalyzerException("Не удалось записать итоговый файл " + absolutePath, e);
        }
        LOG.info("Итоговый файл записан: {}", absolutePath);
        return absolutePath;
    }
}
