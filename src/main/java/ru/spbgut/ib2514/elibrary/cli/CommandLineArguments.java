package ru.spbgut.ib2514.elibrary.cli;

import ru.spbgut.ib2514.elibrary.config.AppConfig;
import ru.spbgut.ib2514.elibrary.exception.AnalyzerException;

import java.nio.file.Path;

/**
 * Разобранные параметры командной строки.
 *
 * @param inputFile  путь к файлу со списком идентификаторов авторов
 * @param outputFile путь к итоговому файлу отчёта
 * @param help       признак запроса подсказки по использованию
 */
public record CommandLineArguments(Path inputFile, Path outputFile, boolean help) {

    /** Параметр, задающий файл с идентификаторами авторов. */
    public static final String INPUT_OPTION = "--input";

    /** Параметр, задающий файл результата. */
    public static final String OUTPUT_OPTION = "--output";

    /** Параметр запроса подсказки. */
    public static final String HELP_OPTION = "--help";

    private static final String SHORT_HELP_OPTION = "-h";
    private static final String OPTION_PREFIX = "--";

    /**
     * Разбирает аргументы командной строки.
     *
     * @param args аргументы, полученные методом {@code main}
     * @return разобранные параметры запуска
     * @throws AnalyzerException если параметр неизвестен или не имеет значения
     */
    public static CommandLineArguments parse(String[] args) {
        Path inputFile = null;
        Path outputFile = null;
        for (int index = 0; index < args.length; index++) {
            String option = args[index];
            if (isHelpOption(option)) {
                return new CommandLineArguments(null, null, true);
            }
            if (INPUT_OPTION.equals(option)) {
                inputFile = Path.of(valueAfter(args, index));
                index++;
            } else if (OUTPUT_OPTION.equals(option)) {
                outputFile = Path.of(valueAfter(args, index));
                index++;
            } else {
                throw new AnalyzerException("Неизвестный параметр командной строки: " + option);
            }
        }
        if (inputFile == null) {
            throw new AnalyzerException("Не указан файл с идентификаторами авторов ("
                    + INPUT_OPTION + " <путь>)");
        }
        Path resultFile = outputFile == null ? Path.of(AppConfig.DEFAULT_OUTPUT_FILE) : outputFile;
        return new CommandLineArguments(inputFile, resultFile, false);
    }

    /**
     * Возвращает текст подсказки по использованию приложения.
     *
     * @return многострочная подсказка
     */
    public static String usage() {
        return """
                Анализатор публикационной активности автора по данным elibrary.ru
                
                Использование:
                  java -jar elibrary-analyzer-all.jar --input <файл> [--output <файл>]
                  java -jar elibrary-analyzer-all.jar gui
                  java -jar elibrary-analyzer-all.jar --help
                
                Параметры:
                  --input  <файл>   файл со списком идентификаторов авторов (по одному в строке)
                  --output <файл>   файл результата в формате JSON
                                    (по умолчанию %s)
                  --help, -h        показать эту подсказку
                
                Без параметров приложение запускает графический интерфейс.
                """.formatted(AppConfig.DEFAULT_OUTPUT_FILE);
    }

    /**
     * Проверяет, является ли параметр запросом подсказки.
     *
     * @param option проверяемый параметр
     * @return {@code true} для {@code --help} и {@code -h}
     */
    private static boolean isHelpOption(String option) {
        return HELP_OPTION.equals(option) || SHORT_HELP_OPTION.equals(option);
    }

    /**
     * Возвращает значение параметра, следующее за его именем.
     *
     * @param args   аргументы командной строки
     * @param index  позиция имени параметра
     * @return значение параметра
     * @throws AnalyzerException если значение отсутствует
     */
    private static String valueAfter(String[] args, int index) {
        int valueIndex = index + 1;
        if (valueIndex >= args.length || args[valueIndex].startsWith(OPTION_PREFIX)) {
            throw new AnalyzerException("Не задано значение параметра " + args[index]);
        }
        return args[valueIndex];
    }
}
