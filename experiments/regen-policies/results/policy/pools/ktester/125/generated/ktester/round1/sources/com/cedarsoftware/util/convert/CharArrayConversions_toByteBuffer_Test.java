package com.cedarsoftware.util.convert;

import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Objects;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CharArrayConversions_toByteBuffer_Test {

    private Converter converter;

    private Charset charset;

    // UTF‑8 converter used by most tests
    private Converter defaultConverter;

    private Charset defaultCharset;

    //     @BeforeEach
    void setupBeforeEach() {
        // Use the real Converter with default options.
        // ConverterOptions is abstract, so we instantiate an anonymous subclass.
        converter = new Converter(new ConverterOptions() {
        });
        // The Charset used by the Converter is obtained from its options.
        // By default it is UTF‑8, but we retrieve it explicitly for clarity.
        charset = converter.getOptions().getCharset();
        assertNotNull(charset, "Converter should provide a non‑null Charset");
        // Initialise the defaults used in several tests.
        defaultConverter = converter;
        defaultCharset = charset;
    }

    /* -------------------------------------------------------------
     *  Helper methods for creating mock converters with a given Charset
     * ------------------------------------------------------------- */
    private static Converter mockConverterWithCharset(Charset charset) {
        Converter mock = mock(Converter.class);
        ConverterOptions options = mock(ConverterOptions.class);
        when(mock.getOptions()).thenReturn(options);
        when(options.getCharset()).thenReturn(charset);
        return mock;
    }

    private static Converter mockConverterWithNullOptions() {
        Converter mock = mock(Converter.class);
        when(mock.getOptions()).thenReturn(null);
        return mock;
    }

    private static Converter mockConverterWithNullCharset() {
        Converter mock = mock(Converter.class);
        ConverterOptions options = mock(ConverterOptions.class);
        when(mock.getOptions()).thenReturn(options);
        when(options.getCharset()).thenReturn(null);
        return mock;
    }

    /* ---------- Valid conversions ---------- */
    private static Stream<Arguments> validConversionsProvider() {
        return Stream.of(// String → UTF‑8
        Arguments.of("Convert a plain String to a ByteBuffer using UTF‑8 charset.", "hello", mockConverterWithCharset(StandardCharsets.UTF_8), "hello".getBytes(StandardCharsets.UTF_8)), // char[] → UTF‑8
        Arguments.of("Convert a char[] to a ByteBuffer; the char array should be turned into a CharBuffer first.", new char[] { 'a', 'b', 'c' }, mockConverterWithCharset(StandardCharsets.UTF_8), "abc".getBytes(StandardCharsets.UTF_8)), // CharBuffer → UTF‑8
        Arguments.of("Convert an existing CharBuffer to a ByteBuffer; the method should simply encode the supplied CharBuffer.", CharBuffer.wrap("test"), mockConverterWithCharset(StandardCharsets.UTF_8), "test".getBytes(StandardCharsets.UTF_8)));
    }

    /* ---------- Empty inputs ---------- */
    private static Stream<Arguments> emptyInputsProvider() {
        return Stream.of(Arguments.of("Convert an empty String; the resulting ByteBuffer should contain no bytes.", "", mockConverterWithCharset(StandardCharsets.UTF_8), 0), Arguments.of("Convert an empty char[]; after wrapping into a CharBuffer the encoder should produce an empty ByteBuffer.", new char[] {}, mockConverterWithCharset(StandardCharsets.UTF_8), 0), Arguments.of("Convert an empty CharBuffer; the encoder must return an empty ByteBuffer.", CharBuffer.wrap(""), mockConverterWithCharset(StandardCharsets.UTF_8), 0));
    }

    /* ---------- Different charset handling ---------- */
    private static Stream<Arguments> charsetHandlingProvider() {
        return Stream.of(// ASCII with ISO‑8859‑1 (identical to UTF‑8)
        Arguments.of("ISO‑8859‑1 should encode basic ASCII characters identically to UTF‑8.", "hello", mockConverterWithCharset(StandardCharsets.ISO_8859_1), "hello".getBytes(StandardCharsets.ISO_8859_1)), // Euro sign with ISO‑8859‑1 → replacement '?'
        Arguments.of("Euro sign is not representable in ISO‑8859‑1; the encoder should replace it with '?' (0x3F).", "€", mockConverterWithCharset(StandardCharsets.ISO_8859_1), "?".getBytes(StandardCharsets.ISO_8859_1)), // Japanese greeting with UTF‑8 (multibyte)
        Arguments.of("Verify that multibyte Unicode characters are correctly encoded with UTF‑8.", "こんにちは", mockConverterWithCharset(StandardCharsets.UTF_8), "こんにちは".getBytes(StandardCharsets.UTF_8)), // Same string encoded with UTF‑16LE
        Arguments.of("Same string encoded with UTF‑16LE; each character should be represented by two little‑endian bytes.", "こんにちは", mockConverterWithCharset(StandardCharsets.UTF_16LE), "こんにちは".getBytes(StandardCharsets.UTF_16LE)));
    }

    /* ---------- Other CharSequence implementations ---------- */
    private static Stream<Arguments> charSequenceProvider() {
        return Stream.of(Arguments.of("StringBuilder implements CharSequence; toByteBuffer should handle it like a regular String.", new StringBuilder("builder"), mockConverterWithCharset(StandardCharsets.UTF_8), "builder".getBytes(StandardCharsets.UTF_8)), Arguments.of("StringBuffer is another CharSequence implementation; conversion must succeed.", new StringBuffer("buffer"), mockConverterWithCharset(StandardCharsets.UTF_8), "buffer".getBytes(StandardCharsets.UTF_8)));
    }

    @Test
    void toByteBuffer_encodesString_usingConverterCharset() {
        // GIVEN
        String source = "Hello, World!";
        // WHEN
        ByteBuffer result = CharArrayConversions.toByteBuffer(source, converter);
        // THEN
        byte[] expected = source.getBytes(charset);
        byte[] actual = new byte[result.remaining()];
        result.get(actual);
        assertArrayEquals(expected, actual, "ByteBuffer should contain UTF‑8 bytes of the source string");
    }

    @Test
    void toByteBuffer_encodesCharArray_usingConverterCharset() {
        // GIVEN
        char[] source = new char[] { 'J', 'a', 'v', 'a' };
        // WHEN
        ByteBuffer result = CharArrayConversions.toByteBuffer(source, converter);
        // THEN
        String asString = new String(source);
        byte[] expected = asString.getBytes(charset);
        byte[] actual = new byte[result.remaining()];
        result.get(actual);
        assertArrayEquals(expected, actual, "ByteBuffer should contain UTF‑8 bytes of the char array");
    }

    @Test
    void toByteBuffer_encodesCharBuffer_usingConverterCharset() {
        // GIVEN
        CharBuffer source = CharBuffer.wrap("BufferTest");
        // WHEN
        ByteBuffer result = CharArrayConversions.toByteBuffer(source, defaultConverter);
        // THEN
        byte[] expected = source.toString().getBytes(defaultCharset);
        byte[] actual = new byte[result.remaining()];
        result.get(actual);
        assertArrayEquals(expected, actual, "ByteBuffer should contain UTF‑8 bytes of the CharBuffer");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("validConversionsProvider")
    void toByteBuffer_validConversions(String description, Object from, Converter conv, byte[] expected) {
        ByteBuffer result = CharArrayConversions.toByteBuffer(from, conv);
        byte[] actual = new byte[result.remaining()];
        result.get(actual);
        assertArrayEquals(expected, actual, description);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("emptyInputsProvider")
    void toByteBuffer_emptyInputs(String description, Object from, Converter conv, int expectedLength) {
        ByteBuffer result = CharArrayConversions.toByteBuffer(from, conv);
        assertEquals(expectedLength, result.remaining(), description);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("charsetHandlingProvider")
    void toByteBuffer_charsetHandling(String description, String source, Converter conv, byte[] expected) {
        ByteBuffer result = CharArrayConversions.toByteBuffer(source, conv);
        byte[] actual = new byte[result.remaining()];
        result.get(actual);
        assertArrayEquals(expected, actual, description);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("charSequenceProvider")
    void toByteBuffer_otherCharSequences(String description, CharSequence source, Converter conv, byte[] expected) {
        ByteBuffer result = CharArrayConversions.toByteBuffer(source, conv);
        byte[] actual = new byte[result.remaining()];
        result.get(actual);
        assertArrayEquals(expected, actual, description);
    }

    /* ---------- Null handling ---------- */
    @Test
    void toByteBuffer_nullSource_throwsNPE() {
        assertThrows(NullPointerException.class, () -> CharArrayConversions.toByteBuffer(null, defaultConverter), "Passing a null source object should result in NullPointerException");
    }

    @Test
    void toByteBuffer_nullConverter_throwsNPE() {
        assertThrows(NullPointerException.class, () -> CharArrayConversions.toByteBuffer("test", null), "A null Converter argument should cause NullPointerException");
    }

    /* ---------- Large data volume ---------- */
    @Test
    void toByteBuffer_largeString_5000_a_bytes() {
        // Build a 5,000‑character string of 'a'
        char[] chars = new char[5000];
        Arrays.fill(chars, 'a');
        String large = new String(chars);
        ByteBuffer result = CharArrayConversions.toByteBuffer(large, defaultConverter);
        assertEquals(5000, result.remaining(), "ByteBuffer length should match the number of characters");
        // Verify every byte equals 0x61 ('a' in UTF‑8)
        while (result.hasRemaining()) {
            assertEquals((byte) 0x61, result.get(), "All bytes should be 0x61 for 'a'");
        }
    }

    /* ---------- Unsupported source type ---------- */
    @Test
    void toByteBuffer_integerSource_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> CharArrayConversions.toByteBuffer(Integer.valueOf(42), defaultConverter), "Integer source should cause IllegalArgumentException");
    }

    @Test
    void toByteBuffer_genericObjectSource_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> CharArrayConversions.toByteBuffer(new Object(), defaultConverter), "Generic Object source should cause IllegalArgumentException");
    }

    /* ---------- Converter internal nulls ---------- */
    @Test
    void toByteBuffer_converterWithNullOptions_throwsNPE() {
        Converter bad = mockConverterWithNullOptions();
        assertThrows(NullPointerException.class, () -> CharArrayConversions.toByteBuffer("test", bad), "Converter with null options should cause NPE");
    }

    @Test
    void toByteBuffer_converterWithNullCharset_throwsNPE() {
        Converter bad = mockConverterWithNullCharset();
        assertThrows(NullPointerException.class, () -> CharArrayConversions.toByteBuffer("test", bad), "Converter with null charset should cause NPE");
    }
}
