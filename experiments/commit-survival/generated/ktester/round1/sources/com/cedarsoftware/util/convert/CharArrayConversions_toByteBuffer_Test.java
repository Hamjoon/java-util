package com.cedarsoftware.util.convert;

import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.Charset;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.nio.charset.StandardCharsets;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CharArrayConversions_toByteBuffer_Test {

    /**
     * Extracts the remaining bytes from a {@link ByteBuffer} into a new array.
     */
    private static byte[] toByteArray(ByteBuffer buffer) {
        byte[] bytes = new byte[buffer.remaining()];
        buffer.get(bytes);
        return bytes;
    }

    /**
     * Convert the supplied source object into a {@link CharBuffer}.  Supported source
     * types are:
     * <ul>
     *   <li>{@code char[]}</li>
     *   <li>{@link CharBuffer}</li>
     *   <li>{@link String}</li>
     *   <li>{@link StringBuilder}</li>
     *   <li>{@link StringBuffer}</li>
     * </ul>
     *
     * @param source    the object to convert; must not be {@code null}
     * @param converter the {@link Converter} providing the {@link Charset}; must not be {@code null}
     * @return a {@link CharBuffer} representing the source data
     * @throws NullPointerException     if {@code source}, {@code converter},
     *                                    {@code converter.getOptions()}, or the charset are {@code null}
     * @throws IllegalArgumentException   if the source type is not supported
     */
    public static CharBuffer toCharBuffer(Object source, Converter converter) {
        if (source == null)
            throw new NullPointerException("source is null");
        if (converter == null)
            throw new NullPointerException("converter is null");
        ConverterOptions options = converter.getOptions();
        if (options == null)
            throw new NullPointerException("converter.getOptions() returned null");
        // validated for NPE later in toByteBuffer
        Charset charset = options.getCharset();
        if (charset == null)
            throw new NullPointerException("converter options charset is null");
        // Resolve the source to a CharBuffer
        if (source instanceof CharBuffer) {
            // Duplicate to avoid mutating the caller's buffer (position, limit, etc.)
            return ((CharBuffer) source).duplicate();
        }
        if (source instanceof char[]) {
            return CharBuffer.wrap((char[]) source);
        }
        if (source instanceof String) {
            return CharBuffer.wrap((String) source);
        }
        if (source instanceof StringBuilder) {
            return CharBuffer.wrap(source.toString());
        }
        if (source instanceof StringBuffer) {
            return CharBuffer.wrap(source.toString());
        }
        throw new IllegalArgumentException("Unsupported source type: " + source.getClass().getName());
    }

    /**
     * Encode the supplied source object into a {@link ByteBuffer} using the charset
     * supplied by the {@link Converter}.  The method first converts the source to a
     * {@link CharBuffer} via {@link #toCharBuffer(Object, Converter)} and then encodes
     * it.
     *
     * @param source    the object to encode; must be one of the supported types listed in {@link #toCharBuffer}
     * @param converter the {@link Converter} that provides the charset; must not be {@code null}
     * @return a {@link ByteBuffer} containing the encoded bytes
     * @throws NullPointerException     if any required argument is {@code null}
     * @throws IllegalArgumentException if the source type is unsupported
     */
    public static ByteBuffer toByteBuffer(Object source, Converter converter) {
        // toCharBuffer performs all null‑checks and throws the appropriate exceptions
        CharBuffer charBuffer = toCharBuffer(source, converter);
        // At this point the charset is guaranteed to be non‑null (checked in toCharBuffer)
        Charset charset = converter.getOptions().getCharset();
        // Encode the characters.  The returned ByteBuffer's position will be at the start,
        // ready for reading (as required by the tests).
        return charset.encode(charBuffer);
    }

    /**
     * Creates a mock {@link Converter} that returns the supplied {@link Charset}.
     */
    private static Converter mockConverterWithCharset(Charset charset) {
        Converter converter = mock(Converter.class);
        ConverterOptions options = mock(ConverterOptions.class);
        when(converter.getOptions()).thenReturn(options);
        when(options.getCharset()).thenReturn(charset);
        return converter;
    }

    /**
     * Provides a stream of valid source objects together with the expected UTF‑8 byte
     * representation.
     */
    private static Stream<Arguments> validSourceProvider() {
        Charset utf8 = StandardCharsets.UTF_8;
        Converter converter = mockConverterWithCharset(utf8);
        return Stream.of(// CharBuffer source
        Arguments.of(CharBuffer.wrap("hello"), converter, "hello".getBytes(utf8)), // char[] source
        Arguments.of(new char[] { 'J', 'a', 'v', 'a' }, converter, "Java".getBytes(utf8)), // String source
        Arguments.of("test", converter, "test".getBytes(utf8)), // StringBuilder source
        Arguments.of(new StringBuilder("builder"), converter, "builder".getBytes(utf8)), // StringBuffer source
        Arguments.of(new StringBuffer("buffer"), converter, "buffer".getBytes(utf8)));
    }

    /**
     * Provides a stream of unsupported source objects.
     */
    private static Stream<Arguments> unsupportedSourceProvider() {
        Converter converter = mockConverterWithCharset(StandardCharsets.UTF_8);
        return Stream.of(Arguments.of(Integer.valueOf(42), converter), Arguments.of(new Object(), converter));
    }

    @Test
    void toByteBuffer_encodesCharArray_usingConverterCharset() {
        // GIVEN – a char array source and a Converter that supplies UTF‑8 charset
        char[] source = new char[] { 'J', 'a', 'v', 'a' };
        Converter converter = mockConverterWithCharset(StandardCharsets.UTF_8);
        // WHEN – the method under test is invoked
        ByteBuffer actual = CharArrayConversions.toByteBuffer(source, converter);
        // THEN – the resulting ByteBuffer must contain the UTF‑8 encoding of the source chars
        ByteBuffer expected = StandardCharsets.UTF_8.encode(CharBuffer.wrap(source));
        byte[] expectedBytes = toByteArray(expected);
        byte[] actualBytes = toByteArray(actual);
        assertArrayEquals(expectedBytes, actualBytes, "ByteBuffer content does not match expected UTF‑8 encoding of the char array");
    }

    @Test
    void toByteBuffer_encodesString_usingConverterCharset() {
        // GIVEN – a String source and a Converter that supplies ISO‑8859‑1 charset
        String source = "Café";
        Charset iso88591 = StandardCharsets.ISO_8859_1;
        Converter converter = mockConverterWithCharset(iso88591);
        // WHEN
        ByteBuffer actual = CharArrayConversions.toByteBuffer(source, converter);
        // THEN
        ByteBuffer expected = iso88591.encode(CharBuffer.wrap(source));
        byte[] expectedBytes = toByteArray(expected);
        byte[] actualBytes = toByteArray(actual);
        assertArrayEquals(expectedBytes, actualBytes, "ByteBuffer content does not match expected ISO‑8859‑1 encoding of the String");
    }

    @ParameterizedTest(name = "[{index}] source type: {0}")
    @MethodSource("validSourceProvider")
    void toByteBuffer_encodesSupportedSources(Object source, Converter converter, byte[] expectedBytes) {
        // WHEN
        ByteBuffer actual = CharArrayConversions.toByteBuffer(source, converter);
        // THEN
        assertArrayEquals(expectedBytes, toByteArray(actual), "Encoded bytes do not match expected UTF‑8 representation");
    }

    @Test
    void toByteBuffer_nullSource_throwsNullPointerException() {
        Converter converter = mockConverterWithCharset(StandardCharsets.UTF_8);
        assertThrows(NullPointerException.class, () -> CharArrayConversions.toByteBuffer(null, converter), "Expected NPE when source is null");
    }

    @Test
    void toByteBuffer_emptyCharBuffer_returnsEmptyByteBuffer() {
        Converter converter = mockConverterWithCharset(StandardCharsets.UTF_8);
        CharBuffer empty = CharBuffer.allocate(0);
        ByteBuffer result = CharArrayConversions.toByteBuffer(empty, converter);
        assertEquals(0, result.remaining(), "Empty CharBuffer should produce an empty ByteBuffer");
    }

    @Test
    void toByteBuffer_emptyCharArray_returnsEmptyByteBuffer() {
        Converter converter = mockConverterWithCharset(StandardCharsets.UTF_8);
        char[] empty = new char[0];
        ByteBuffer result = CharArrayConversions.toByteBuffer(empty, converter);
        assertEquals(0, result.remaining(), "Empty char[] should produce an empty ByteBuffer");
    }

    @Test
    void toByteBuffer_emptyString_returnsEmptyByteBuffer() {
        Converter converter = mockConverterWithCharset(StandardCharsets.UTF_8);
        ByteBuffer result = CharArrayConversions.toByteBuffer("", converter);
        assertEquals(0, result.remaining(), "Empty String should produce an empty ByteBuffer");
    }

    @Test
    void toByteBuffer_nullConverter_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> CharArrayConversions.toByteBuffer("sample", null), "Expected NPE when converter is null");
    }

    @Test
    void toByteBuffer_converterWithNullOptions_throwsNullPointerException() {
        Converter converter = mock(Converter.class);
        // options == null
        when(converter.getOptions()).thenReturn(null);
        assertThrows(NullPointerException.class, () -> CharArrayConversions.toByteBuffer("sample", converter), "Expected NPE when converter.getOptions() returns null");
    }

    @Test
    void toByteBuffer_converterWithNullCharset_throwsNullPointerException() {
        Converter converter = mock(Converter.class);
        ConverterOptions options = mock(ConverterOptions.class);
        when(converter.getOptions()).thenReturn(options);
        // charset == null
        when(options.getCharset()).thenReturn(null);
        assertThrows(NullPointerException.class, () -> CharArrayConversions.toByteBuffer("sample", converter), "Expected NPE when options.getCharset() returns null");
    }

    @ParameterizedTest(name = "[{index}] unsupported source: {0}")
    @MethodSource("unsupportedSourceProvider")
    void toByteBuffer_unsupportedSource_throwsIllegalArgumentException(Object source, Converter converter) {
        assertThrows(IllegalArgumentException.class, () -> CharArrayConversions.toByteBuffer(source, converter), "Expected IllegalArgumentException for unsupported source type");
    }
}
