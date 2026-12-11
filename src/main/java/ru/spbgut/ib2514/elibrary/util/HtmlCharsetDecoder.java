package ru.spbgut.ib2514.elibrary.util;

import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.Charset;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;

/**
 * Определение кодировки полученной HTML-страницы. Страницы eLibrary
 * отдаются в UTF-8, однако исторические разделы сайта используют
 * windows-1251, поэтому применяется двухступенчатое определение.
 */
public final class HtmlCharsetDecoder {

    private static final Charset WINDOWS_1251 = Charset.forName("windows-1251");

    private HtmlCharsetDecoder() {
        throw new UnsupportedOperationException("Класс содержит только статические методы");
    }

    /**
     * Преобразует байты страницы в строку, выбирая кодировку автоматически.
     *
     * @param content байты полученной страницы
     * @return текст страницы
     * @throws IllegalArgumentException если массив байтов равен {@code null}
     */
    public static String decode(byte[] content) {
        if (content == null) {
            throw new IllegalArgumentException("Массив байтов страницы не может быть null");
        }
        String utf8Text = decodeStrictly(content, StandardCharsets.UTF_8);
        return utf8Text != null ? utf8Text : new String(content, WINDOWS_1251);
    }

    /**
     * Пытается декодировать байты в указанной кодировке без замены символов.
     *
     * @param content байты страницы
     * @param charset проверяемая кодировка
     * @return текст страницы или {@code null}, если байты не являются корректной
     *         последовательностью в данной кодировке
     */
    private static String decodeStrictly(byte[] content, Charset charset) {
        try {
            return charset.newDecoder()
                    .onMalformedInput(CodingErrorAction.REPORT)
                    .onUnmappableCharacter(CodingErrorAction.REPORT)
                    .decode(ByteBuffer.wrap(content))
                    .toString();
        } catch (CharacterCodingException e) {
            return null;
        }
    }
}
