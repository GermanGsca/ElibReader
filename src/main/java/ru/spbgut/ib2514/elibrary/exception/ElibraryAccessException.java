package ru.spbgut.ib2514.elibrary.exception;

/**
 * Исключение, возникающее при невозможности получить или разобрать
 * страницу eLibrary: сетевой сбой, отказ сервера, страница-заглушка.
 */
public class ElibraryAccessException extends AnalyzerException {

    /**
     * Создаёт исключение с пояснением причины.
     *
     * @param message текст сообщения об ошибке
     */
    public ElibraryAccessException(String message) {
        super(message);
    }

    /**
     * Создаёт исключение с пояснением причины и исходной ошибкой.
     *
     * @param message текст сообщения об ошибке
     * @param cause   исходное исключение
     */
    public ElibraryAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}
