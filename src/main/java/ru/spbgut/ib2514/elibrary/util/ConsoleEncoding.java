package ru.spbgut.ib2514.elibrary.util;

import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.PrintStream;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

/**
 * Настройка кодировки стандартных потоков вывода.
 * <p>
 * Консоль Windows по умолчанию использует кодовую страницу 866, поэтому
 * кириллический текст, выводимый JVM, отображается некорректно. Класс
 * подставляет в {@code System.out} и {@code System.err} поток с кодировкой
 * консоли, а при перенаправлении вывода — с кодировкой UTF-8.
 */
public final class ConsoleEncoding {

    private static final String NATIVE_ENCODING_PROPERTY = "native.encoding";

    private ConsoleEncoding() {
        throw new UnsupportedOperationException("Класс содержит только статические методы");
    }

    /**
     * Настраивает кодировку стандартных потоков вывода на кодировку консоли.
     */
    public static void configure() {
        Charset charset = resolveCharset();
        System.setOut(new PrintStream(new FileOutputStream(FileDescriptor.out), true, charset));
        System.setErr(new PrintStream(new FileOutputStream(FileDescriptor.err), true, charset));
    }

    /**
     * Определяет кодировку, которую следует использовать для вывода.
     *
     * @return кодировка консоли для интерактивного режима либо UTF-8
     *         при перенаправлении вывода в файл
     */
    private static Charset resolveCharset() {
        if (System.console() == null) {
            return StandardCharsets.UTF_8;
        }
        String nativeEncoding = System.getProperty(NATIVE_ENCODING_PROPERTY);
        if (nativeEncoding == null || nativeEncoding.isBlank()) {
            return StandardCharsets.UTF_8;
        }
        try {
            return Charset.forName(nativeEncoding);
        } catch (IllegalArgumentException e) {
            return StandardCharsets.UTF_8;
        }
    }
}
