package ru.spbgut.ib2514.elibrary.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Тесты определения кодировки полученных страниц.
 */
class HtmlCharsetDecoderTest {

    @Test
    @DisplayName("Страница в UTF-8 читается корректно")
    void shouldDecodeUtf8() {
        byte[] content = "Публикационная активность".getBytes(StandardCharsets.UTF_8);

        assertEquals("Публикационная активность", HtmlCharsetDecoder.decode(content));
    }

    @Test
    @DisplayName("Страница в windows-1251 распознаётся и читается корректно")
    void shouldDecodeWindows1251() {
        byte[] content = "Публикационная активность".getBytes(Charset.forName("windows-1251"));

        assertEquals("Публикационная активность", HtmlCharsetDecoder.decode(content));
    }

    @Test
    @DisplayName("Пустой массив байтов даёт пустую строку")
    void shouldDecodeEmptyContent() {
        assertEquals("", HtmlCharsetDecoder.decode(new byte[0]));
    }

    @Test
    @DisplayName("Передача null приводит к исключению")
    void shouldRejectNullContent() {
        assertThrows(IllegalArgumentException.class, () -> HtmlCharsetDecoder.decode(null));
    }
}
