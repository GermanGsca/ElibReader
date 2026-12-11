package ru.spbgut.ib2514.elibrary;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ru.spbgut.ib2514.elibrary.cli.AnalyzerCli;
import ru.spbgut.ib2514.elibrary.gui.MainWindow;
import ru.spbgut.ib2514.elibrary.util.ConsoleEncoding;

/**
 * Точка входа в приложение. Без параметров запускается графический интерфейс,
 * с параметрами — консольный анализ публикационной активности.
 * Класс не наследует {@code Application}, что позволяет запускать
 * JavaFX-приложение из исполняемого jar-файла.
 */
public final class Launcher {

    private static final Logger LOG = LogManager.getLogger(Launcher.class);

    private static final String GUI_COMMAND = "gui";

    private Launcher() {
        throw new UnsupportedOperationException("Класс точки входа не предназначен для создания экземпляров");
    }

    /**
     * Запускает приложение в консольном или графическом режиме.
     *
     * @param args аргументы командной строки
     */
    public static void main(String[] args) {
        ConsoleEncoding.configure();
        if (args.length == 0 || GUI_COMMAND.equalsIgnoreCase(args[0])) {
            LOG.info("Запуск графического интерфейса");
            MainWindow.launchApp();
            return;
        }
        int exitCode = new AnalyzerCli().run(args);
        if (exitCode != 0) {
            System.exit(exitCode);
        }
    }
}
