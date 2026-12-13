package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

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
     * Creates a mock {@link Converter} that returns the supplied {@link Charset}.
     */
    private static Converter mockConverterWithCharset(Charset charset) {
        Converter converter = mock(Converter.class);
        ConverterOptions options = mock(ConverterOptions.class);
        when(converter.getOptions()).thenReturn(options);
        when(options.getCharset()).thenReturn(charset);
        return converter;
    }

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

    private static Stream<Arguments> unsupportedSourceProvider() {
        Converter converter = mockConverterWithCharset(StandardCharsets.UTF_8);
        return Stream.of(Arguments.of(Integer.valueOf(42), converter), Arguments.of(new Object(), converter));
    }

    /**
     * Verifies that {@code CharArrayConversions.toByteBuffer(Object, Converter)} correctly
     * encodes a {@code char[]} using the charset supplied by the {@link Converter}.
     */
    @Test
    void toByteBuffer_encodesCharArray_usingConverterCharset() {
        // GIVEN – a char array source and a Converter that supplies UTF‑8 charset
        char[] source = new char[] { 'J', 'a', 'v', 'a' };
        Converter converter = mock(Converter.class);
        ConverterOptions options = mock(ConverterOptions.class);
        when(converter.getOptions()).thenReturn(options);
        when(options.getCharset()).thenReturn(StandardCharsets.UTF_8);
        // WHEN – the method under test is invoked
        ByteBuffer actual = CharArrayConversions.toByteBuffer(source, converter);
        // THEN – the resulting ByteBuffer must contain the UTF‑8 encoding of the source chars
        ByteBuffer expected = StandardCharsets.UTF_8.encode(CharBuffer.wrap(source));
        // Compare the underlying byte arrays (position, limit, etc. are not guaranteed to match)
        byte[] expectedBytes = new byte[expected.remaining()];
        expected.get(expectedBytes);
        byte[] actualBytes = new byte[actual.remaining()];
        actual.get(actualBytes);
        assertArrayEquals(expectedBytes, actualBytes, "ByteBuffer content does not match expected UTF‑8 encoding of the char array");
    }

    /**
     * Verifies that a {@code String} source is also correctly handled – the static
     * {@code toCharBuffer} method should turn the String into a CharBuffer,
     * which is then encoded.
     */
    @Test
    void toByteBuffer_encodesString_usingConverterCharset() {
        // GIVEN – a String source and a Converter that supplies ISO‑8859‑1 charset
        String source = "Café";
        Converter converter = mock(Converter.class);
        ConverterOptions options = mock(ConverterOptions.class);
        Charset iso88591 = StandardCharsets.ISO_8859_1;
        when(converter.getOptions()).thenReturn(options);
        when(options.getCharset()).thenReturn(iso88591);
        // WHEN
        ByteBuffer actual = CharArrayConversions.toByteBuffer(source, converter);
        // THEN
        ByteBuffer expected = iso88591.encode(CharBuffer.wrap(source));
        byte[] expectedBytes = new byte[expected.remaining()];
        expected.get(expectedBytes);
        byte[] actualBytes = new byte[actual.remaining()];
        actual.get(actualBytes);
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
