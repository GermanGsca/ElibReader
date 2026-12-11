package ru.spbgut.ib2514.elibrary.exception;

/**
 * Исключение, возникающее, когда eLibrary требует подтверждения «я не робот».
 * Повторные запросы в этом случае не выполняются, так как ограничение
 * действует на адрес отправителя запросов.
 */
public class CaptchaRequiredException extends ElibraryAccessException {

    /**
     * Создаёт исключение с пояснением причины.
     *
     * @param message текст сообщения об ошибке
     */
    public CaptchaRequiredException(String message) {
        super(message);
    }
}
