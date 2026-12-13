package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CharBufferConversions_toByteBuffer_Test {

    /**
     * Shared {@link Converter} instance used by all tests.
     */
    private static Converter sharedConverter;

    /* --------------------------------------------------------------------- */
    private static final class MyCharSequence implements CharSequence {

        private final String data;

        MyCharSequence(String data) {
            this.data = data;
        }

        @Override
        public int length() {
            return data.length();
        }

        @Override
        public char charAt(int index) {
            return data.charAt(index);
        }

        @Override
        public CharSequence subSequence(int start, int end) {
            return data.subSequence(start, end);
        }

        @Override
        public String toString() {
            return data;
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Use a mock Converter with UTF‑8 as the default charset for the shared instance.
        sharedConverter = mockConverterWith(StandardCharsets.UTF_8);
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the shared converter reference.
        sharedConverter = null;
    }

    /* --------------------------------------------------------------------- */
    private static Converter mockConverterWith(Charset charset) {
        Converter mockConverter = mock(Converter.class);
        ConverterOptions mockOptions = mock(ConverterOptions.class);
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        when(mockOptions.getCharset()).thenReturn(charset);
        return mockConverter;
    }

    private static Stream<Arguments> normalCharSequenceProvider() {
        return Stream.of(Arguments.of("Hello World", StandardCharsets.UTF_8, "String → UTF‑8"), Arguments.of(new StringBuilder("abc"), StandardCharsets.US_ASCII, "StringBuilder → US‑ASCII"), Arguments.of(new StringBuffer("xyz"), StandardCharsets.ISO_8859_1, "StringBuffer → ISO‑8859‑1"));
    }

    private static Stream<Arguments> charArrayAndBufferProvider() {
        return Stream.of(Arguments.of(new char[] { 'J', 'a', 'v', 'a' }, StandardCharsets.UTF_16BE, "char[] → UTF‑16BE"), Arguments.of(CharBuffer.wrap("buffer"), StandardCharsets.UTF_16LE, "CharBuffer → UTF‑16LE"));
    }

    private static Stream<Arguments> charsetEdgeCaseProvider() {
        return Stream.of(// Euro sign not representable in ISO‑8859‑1 -> replacement '?'
        Arguments.of("€", StandardCharsets.ISO_8859_1, "ISO‑8859‑1 replacement for Euro sign"), // Emoji in UTF‑8 (full 4‑byte sequence)
        Arguments.of("😀", StandardCharsets.UTF_8, "UTF‑8 encoding of emoji"), // NUL character in UTF‑8
        Arguments.of("\u0000test", StandardCharsets.UTF_8, "UTF‑8 encoding of string with leading NUL"), // Musical symbol G‑clef in UTF‑16BE
        Arguments.of("\uD834\uDD1E", StandardCharsets.UTF_16BE, "UTF‑16BE encoding of surrogate pair (G‑clef)"), // Char array surrogate pair → UTF‑8
        Arguments.of(new char[] { '\uD83D', '\uDE00' }, StandardCharsets.UTF_8, "UTF‑8 encoding of char[] surrogate pair (grinning face)"), // 'ñ' not representable in US‑ASCII -> replacement '?'
        Arguments.of("ñ", StandardCharsets.US_ASCII, "US‑ASCII replacement for 'ñ'"));
    }

    private static Stream<Arguments> emptyInputProvider() {
        return Stream.of(Arguments.of("", StandardCharsets.UTF_8, "Empty String → UTF‑8"), Arguments.of(new char[] {}, StandardCharsets.UTF_16LE, "Empty char[] → UTF‑16LE"));
    }

    @Test
    void toByteBuffer_encodesStringUsingDefaultCharset() {
        // GIVEN
        // contains ASCII and non‑ASCII characters
        String source = "Hello, 世界";
        Charset expectedCharset = StandardCharsets.UTF_8;
        // WHEN
        ByteBuffer result = CharBufferConversions.toByteBuffer(source, sharedConverter);
        // THEN
        assertNotNull(result, "Resulting ByteBuffer must not be null");
        // The buffer should be ready for reading (position = 0, limit = number of bytes)
        assertEquals(0, result.position(), "ByteBuffer position should be 0 before reading");
        int expectedLength = source.getBytes(expectedCharset).length;
        assertEquals(expectedLength, result.remaining(), "ByteBuffer should contain exactly the UTF‑8 bytes of the source string");
        // Verify the actual byte content
        byte[] actualBytes = new byte[result.remaining()];
        result.get(actualBytes);
        byte[] expectedBytes = source.getBytes(expectedCharset);
        assertArrayEquals(expectedBytes, actualBytes, "ByteBuffer content must match the UTF‑8 encoding of the source string");
    }

    @Test
    void toByteBuffer_encodesCharBufferArgument() {
        // GIVEN
        CharBuffer source = CharBuffer.wrap("CharBuffer test");
        Charset expectedCharset = StandardCharsets.UTF_8;
        Converter converter = mockConverterWith(expectedCharset);
        // WHEN
        ByteBuffer result = CharBufferConversions.toByteBuffer(source, converter);
        // THEN
        assertNotNull(result);
        byte[] expected = source.toString().getBytes(expectedCharset);
        byte[] actual = new byte[result.remaining()];
        result.get(actual);
        assertArrayEquals(expected, actual);
    }

    @Test
    void toByteBuffer_handlesEmptyString() {
        // GIVEN
        String source = "";
        Charset expectedCharset = StandardCharsets.UTF_8;
        Converter converter = mockConverterWith(expectedCharset);
        // WHEN
        ByteBuffer result = CharBufferConversions.toByteBuffer(source, converter);
        // THEN
        assertNotNull(result);
        assertEquals(0, result.remaining(), "Encoding an empty string should produce a ByteBuffer with zero remaining bytes");
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("normalCharSequenceProvider")
    void toByteBuffer_normalCharSequence(Object from, Charset charset, String description) {
        // GIVEN
        Converter converter = mockConverterWith(charset);
        // CharSequence implementations override toString()
        String sourceString = from.toString();
        byte[] expected = sourceString.getBytes(charset);
        // WHEN
        ByteBuffer result = CharBufferConversions.toByteBuffer(from, converter);
        // THEN
        assertNotNull(result, "Result must not be null");
        assertEquals(0, result.position(), "ByteBuffer should be ready for reading (position == 0)");
        assertEquals(expected.length, result.remaining(), "ByteBuffer length must match the expected encoded byte count");
        byte[] actual = new byte[result.remaining()];
        result.get(actual);
        assertArrayEquals(expected, actual, "Encoded bytes differ from expected");
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("charArrayAndBufferProvider")
    void toByteBuffer_charArrayAndBuffer(Object from, Charset charset, String description) {
        // GIVEN
        Converter converter = mockConverterWith(charset);
        String sourceString;
        if (from instanceof char[]) {
            sourceString = new String((char[]) from);
        } else {
            // CharBuffer
            sourceString = from.toString();
        }
        byte[] expected = sourceString.getBytes(charset);
        // WHEN
        ByteBuffer result = CharBufferConversions.toByteBuffer(from, converter);
        // THEN
        assertNotNull(result);
        byte[] actual = new byte[result.remaining()];
        result.get(actual);
        assertArrayEquals(expected, actual);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void toByteBuffer_nullSource_throwsNPE() {
        Converter converter = mockConverterWith(StandardCharsets.UTF_8);
        assertThrows(NullPointerException.class, () -> CharBufferConversions.toByteBuffer(null, converter), "Null source should cause NullPointerException");
    }

    @Test
    void toByteBuffer_nullConverter_throwsNPE() {
        assertThrows(NullPointerException.class, () -> CharBufferConversions.toByteBuffer("test", null), "Null converter should cause NullPointerException");
    }

    @Test
    void toByteBuffer_converterWithNullCharset_throwsNPE() {
        // Mock a Converter whose options return a null Charset
        Converter mockConverter = mock(Converter.class);
        ConverterOptions mockOptions = mock(ConverterOptions.class);
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        when(mockOptions.getCharset()).thenReturn(null);
        assertThrows(NullPointerException.class, () -> CharBufferConversions.toByteBuffer("test", mockConverter), "Null charset should cause NullPointerException when encode() is invoked");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void toByteBuffer_unsupportedInteger_throwsIAE() {
        Converter converter = mockConverterWith(StandardCharsets.UTF_8);
        assertThrows(IllegalArgumentException.class, () -> CharBufferConversions.toByteBuffer(12345, converter), "Integer source should trigger IllegalArgumentException");
    }

    @Test
    void toByteBuffer_unsupportedObject_throwsIAE() {
        Converter converter = mockConverterWith(StandardCharsets.UTF_8);
        assertThrows(IllegalArgumentException.class, () -> CharBufferConversions.toByteBuffer(new Object(), converter), "Generic Object source should trigger IllegalArgumentException");
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("charsetEdgeCaseProvider")
    void toByteBuffer_charsetEdgeCases(Object from, Charset charset, String description) {
        // GIVEN
        Converter converter = mockConverterWith(charset);
        String sourceString;
        if (from instanceof char[]) {
            sourceString = new String((char[]) from);
        } else {
            sourceString = from.toString();
        }
        byte[] expected = sourceString.getBytes(charset);
        // WHEN
        ByteBuffer result = CharBufferConversions.toByteBuffer(from, converter);
        // THEN
        assertNotNull(result);
        byte[] actual = new byte[result.remaining()];
        result.get(actual);
        assertArrayEquals(expected, actual, "Encoded bytes for edge‑case charset do not match expected replacement behavior");
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("emptyInputProvider")
    void toByteBuffer_emptyInputs(Object from, Charset charset, String description) {
        Converter converter = mockConverterWith(charset);
        ByteBuffer result = CharBufferConversions.toByteBuffer(from, converter);
        assertNotNull(result);
        assertEquals(0, result.remaining(), "Encoding an empty input must produce an empty ByteBuffer");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void toByteBuffer_slicedCharBuffer_encodesRemaining() {
        // GIVEN
        CharBuffer cb = CharBuffer.wrap("sliceMe");
        // points to 'i'
        cb.position(2);
        // limit at 'e' (exclusive), remaining = "ice"
        cb.limit(5);
        Converter converter = mockConverterWith(StandardCharsets.UTF_8);
        byte[] expected = "ice".getBytes(StandardCharsets.UTF_8);
        // WHEN
        ByteBuffer result = CharBufferConversions.toByteBuffer(cb, converter);
        // THEN
        assertNotNull(result);
        byte[] actual = new byte[result.remaining()];
        result.get(actual);
        assertArrayEquals(expected, actual);
    }

    @Test
    void toByteBuffer_readOnlyCharBuffer_encodesCorrectly() {
        // GIVEN
        CharBuffer cb = CharBuffer.wrap("readonly").asReadOnlyBuffer();
        Converter converter = mockConverterWith(StandardCharsets.UTF_8);
        byte[] expected = "readonly".getBytes(StandardCharsets.UTF_8);
        // WHEN
        ByteBuffer result = CharBufferConversions.toByteBuffer(cb, converter);
        // THEN
        assertNotNull(result);
        byte[] actual = new byte[result.remaining()];
        result.get(actual);
        assertArrayEquals(expected, actual);
    }

    @Test
    void toByteBuffer_customCharSequence_encodesUsingProvidedCharset() {
        // GIVEN
        MyCharSequence seq = new MyCharSequence("custom");
        Converter converter = mockConverterWith(StandardCharsets.US_ASCII);
        byte[] expected = "custom".getBytes(StandardCharsets.US_ASCII);
        // WHEN
        ByteBuffer result = CharBufferConversions.toByteBuffer(seq, converter);
        // THEN
        assertNotNull(result);
        byte[] actual = new byte[result.remaining()];
        result.get(actual);
        assertArrayEquals(expected, actual);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void toByteBuffer_largeString_isFullyEncoded() {
        // GIVEN
        String large = String.join("", java.util.Collections.nCopies(1000, "a"));
        Converter converter = mockConverterWith(StandardCharsets.UTF_8);
        byte[] expected = large.getBytes(StandardCharsets.UTF_8);
        // WHEN
        ByteBuffer result = CharBufferConversions.toByteBuffer(large, converter);
        // THEN
        assertNotNull(result);
        assertEquals(1000, result.remaining(), "ByteBuffer should contain 1000 bytes for 1000 'a' characters");
        byte[] actual = new byte[result.remaining()];
        result.get(actual);
        assertArrayEquals(expected, actual);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void toByteBuffer_invalidCharBufferState_throwsIllegalArgumentException() {
        // GIVEN
        CharBuffer cb = CharBuffer.allocate(10);
        cb.position(8);
        // illegal state
        cb.limit(5);
        Converter converter = mockConverterWith(StandardCharsets.UTF_8);
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> CharBufferConversions.toByteBuffer(cb, converter), "Encoding a CharBuffer with position > limit must throw IllegalArgumentException");
    }
}
