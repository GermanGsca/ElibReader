package ru.spbgut.ib2514.elibrary.exception;

/**
 * Базовое проверяемое на уровне приложения исключение анализатора.
 * Используется для ошибок входных данных и разбора ответов eLibrary.
 */
public class AnalyzerException extends RuntimeException {

    /**
     * Создаёт исключение с пояснением причины.
     *
     * @param message текст сообщения об ошибке
     */
    public AnalyzerException(String message) {
        super(message);
    }

    /**
     * Создаёт исключение с пояснением причины и исходной ошибкой.
     *
     * @param message текст сообщения об ошибке
     * @param cause   исходное исключение
     */
    public AnalyzerException(String message, Throwable cause) {
        super(message, cause);
    }
}
