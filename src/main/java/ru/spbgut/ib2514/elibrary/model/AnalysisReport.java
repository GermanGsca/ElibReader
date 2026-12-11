package ru.spbgut.ib2514.elibrary.model;

import java.util.List;

/**
 * Единый результат работы приложения: статистика по всем запрошенным авторам
 * и перечень авторов, данные которых получить не удалось.
 *
 * @param generatedAt момент формирования отчёта в формате ISO-8601
 * @param authors     статистика успешно обработанных авторов
 * @param failures    авторы, обработка которых завершилась ошибкой
 */
public record AnalysisReport(
        String generatedAt,
        List<AuthorStatistics> authors,
        List<FailedAuthor> failures) {

    /**
     * Возвращает неизменяемую копию списка статистики.
     *
     * @return статистика авторов
     */
    @Override
    public List<AuthorStatistics> authors() {
        return List.copyOf(authors);
    }

    /**
     * Возвращает неизменяемую копию списка ошибок.
     *
     * @return сведения об авторах с ошибками
     */
    @Override
    public List<FailedAuthor> failures() {
        return List.copyOf(failures);
    }

    /**
     * Проверяет, что отчёт не содержит ни одной успешно обработанной записи.
     *
     * @return {@code true}, если статистика отсутствует
     */
    public boolean isEmpty() {
        return authors.isEmpty();
    }
}
