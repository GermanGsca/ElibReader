package ru.spbgut.ib2514.elibrary.cli;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ru.spbgut.ib2514.elibrary.exception.AnalyzerException;
import ru.spbgut.ib2514.elibrary.model.AnalysisReport;
import ru.spbgut.ib2514.elibrary.report.ConsoleReportPrinter;
import ru.spbgut.ib2514.elibrary.report.JsonReportWriter;
import ru.spbgut.ib2514.elibrary.service.PublicationActivityAnalyzer;

import java.nio.file.Path;

/**
 * Консольный режим работы приложения: разбор параметров, запуск анализа,
 * вывод отчёта в консоль и запись единого выходного файла.
 */
public class AnalyzerCli {

    private static final Logger LOG = LogManager.getLogger(AnalyzerCli.class);

    private static final int EXIT_SUCCESS = 0;
    private static final int EXIT_FAILURE = 1;

    private final PublicationActivityAnalyzer analyzer;
    private final JsonReportWriter reportWriter;
    private final ConsoleReportPrinter reportPrinter;

    /**
     * Создаёт консольный обработчик с настройками по умолчанию.
     */
    public AnalyzerCli() {
        this(new PublicationActivityAnalyzer(), new JsonReportWriter(), new ConsoleReportPrinter());
    }

    /**
     * Создаёт консольный обработчик с заданными зависимостями.
     *
     * @param analyzer      анализатор публикационной активности
     * @param reportWriter  писатель итогового файла
     * @param reportPrinter печать отчёта в консоль
     */
    public AnalyzerCli(PublicationActivityAnalyzer analyzer,
                       JsonReportWriter reportWriter,
                       ConsoleReportPrinter reportPrinter) {
        this.analyzer = analyzer;
        this.reportWriter = reportWriter;
        this.reportPrinter = reportPrinter;
    }

    /**
     * Выполняет приложение в консольном режиме.
     *
     * @param args аргументы командной строки
     * @return код завершения: 0 — успех, 1 — ошибка
     */
    public int run(String[] args) {
        try {
            CommandLineArguments arguments = CommandLineArguments.parse(args);
            if (arguments.help()) {
                System.out.println(CommandLineArguments.usage());
                return EXIT_SUCCESS;
            }
            return executeAnalysis(arguments);
        } catch (AnalyzerException e) {
            LOG.error("Ошибка выполнения: {}", e.getMessage());
            System.out.println();
            System.out.println(CommandLineArguments.usage());
            return EXIT_FAILURE;
        }
    }

    /**
     * Выполняет анализ и сохранение результата.
     *
     * @param arguments разобранные параметры запуска
     * @return код завершения
     */
    private int executeAnalysis(CommandLineArguments arguments) {
        LOG.info("Запуск анализа по файлу {}", arguments.inputFile());
        AnalysisReport report = analyzer.analyze(arguments.inputFile());
        reportPrinter.print(report);
        Path writtenFile = reportWriter.write(report, arguments.outputFile());
        if (report.isEmpty()) {
            LOG.error("Ни по одному автору данные получить не удалось, файл {} содержит только ошибки",
                    writtenFile);
            return EXIT_FAILURE;
        }
        LOG.info("Результат сохранён в файл {}", writtenFile);
        return EXIT_SUCCESS;
    }
}
