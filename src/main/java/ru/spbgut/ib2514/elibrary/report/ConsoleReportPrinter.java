package ru.spbgut.ib2514.elibrary.report;

import ru.spbgut.ib2514.elibrary.model.AnalysisReport;
import ru.spbgut.ib2514.elibrary.model.AuthorStatistics;
import ru.spbgut.ib2514.elibrary.model.FailedAuthor;
import ru.spbgut.ib2514.elibrary.model.Publication;

import java.io.PrintStream;
import java.util.List;

/**
 * Вывод итогов анализа в консоль в виде таблицы и перечня
 * публикаций без цитирований.
 */
public class ConsoleReportPrinter {

    private static final int ID_WIDTH = 10;
    private static final int NAME_WIDTH = 34;
    private static final int SEPARATOR_WIDTH = 86;

    private final PrintStream out;

    /**
     * Создаёт печатающее устройство, направленное в стандартный поток вывода.
     */
    public ConsoleReportPrinter() {
        this(System.out);
    }

    /**
     * Создаёт печатающее устройство с заданным потоком вывода.
     *
     * @param out поток вывода
     */
    public ConsoleReportPrinter(PrintStream out) {
        this.out = out;
    }

    /**
     * Печатает полный отчёт: заголовок, сводную таблицу и детализацию.
     *
     * @param report отчёт по всем авторам
     */
    public void print(AnalysisReport report) {
        printHeader(report);
        printSummaryTable(report.authors());
        printZeroCitedDetails(report.authors());
        printFailures(report.failures());
    }

    /**
     * Печатает заголовок отчёта.
     *
     * @param report отчёт по всем авторам
     */
    private void printHeader(AnalysisReport report) {
        out.println("=".repeat(SEPARATOR_WIDTH));
        out.println("  АНАЛИЗ ПУБЛИКАЦИОННОЙ АКТИВНОСТИ АВТОРОВ ПО ДАННЫМ ELIBRARY.RU");
        out.println("  Отчёт сформирован: " + report.generatedAt());
        out.println("=".repeat(SEPARATOR_WIDTH));
    }

    /**
     * Печатает сводную таблицу по авторам.
     *
     * @param authors статистика авторов
     */
    private void printSummaryTable(List<AuthorStatistics> authors) {
        out.printf("%-" + ID_WIDTH + "s%-" + NAME_WIDTH + "s%7s%11s%7s%10s%n",
                "ID", "ФИО автора", "Статей", "Без цит.", "Хирш", "Цитир.");
        out.println("-".repeat(SEPARATOR_WIDTH));
        authors.forEach(this::printSummaryRow);
        out.println("-".repeat(SEPARATOR_WIDTH));
    }

    /**
     * Печатает одну строку сводной таблицы.
     *
     * @param statistics статистика автора
     */
    private void printSummaryRow(AuthorStatistics statistics) {
        out.printf("%-" + ID_WIDTH + "s%-" + NAME_WIDTH + "s%7d%11d%7d%10d%n",
                statistics.authorId(),
                abbreviate(statistics.authorName(), NAME_WIDTH - 2),
                statistics.publicationCount(),
                statistics.zeroCitedCount(),
                statistics.hirschIndex(),
                statistics.totalCitations());
    }

    /**
     * Печатает перечень публикаций без цитирований по каждому автору.
     *
     * @param authors статистика авторов
     */
    private void printZeroCitedDetails(List<AuthorStatistics> authors) {
        out.println();
        out.println("ПУБЛИКАЦИИ БЕЗ ЦИТИРОВАНИЙ");
        out.println("-".repeat(SEPARATOR_WIDTH));
        authors.forEach(this::printAuthorDetails);
    }

    /**
     * Печатает детализацию по одному автору.
     *
     * @param statistics статистика автора
     */
    private void printAuthorDetails(AuthorStatistics statistics) {
        out.printf("Автор %s — %s (публикаций без цитирований: %d)%n",
                statistics.authorId(),
                statistics.authorName(),
                statistics.zeroCitedCount());
        if (statistics.zeroCitedPublications().isEmpty()) {
            out.println("  Таких публикаций нет.");
            return;
        }
        printPublications(statistics.zeroCitedPublications());
    }

    /**
     * Печатает нумерованный список публикаций.
     *
     * @param publications публикации без цитирований
     */
    private void printPublications(List<Publication> publications) {
        for (int index = 0; index < publications.size(); index++) {
            Publication publication = publications.get(index);
            out.printf("  %2d. %s%n", index + 1, publication.title());
            out.printf("      Место публикации: %s%n",
                    publication.source().isEmpty() ? "не указано" : publication.source());
        }
    }

    /**
     * Печатает перечень авторов, данные которых получить не удалось.
     *
     * @param failures сведения об ошибках
     */
    private void printFailures(List<FailedAuthor> failures) {
        if (failures.isEmpty()) {
            return;
        }
        out.println();
        out.println("АВТОРЫ, ОБРАБОТАННЫЕ С ОШИБКОЙ");
        out.println("-".repeat(SEPARATOR_WIDTH));
        failures.forEach(failure ->
                out.printf("Автор %s: %s%n", failure.authorId(), failure.reason()));
    }

    /**
     * Сокращает длинный текст до заданной ширины.
     *
     * @param text      исходный текст
     * @param maxLength предельная длина
     * @return текст, при необходимости сокращённый с многоточием
     */
    private String abbreviate(String text, int maxLength) {
        if (text == null || text.length() <= maxLength) {
            return text == null ? "" : text;
        }
        return text.substring(0, maxLength - 1) + "…";
    }
}
