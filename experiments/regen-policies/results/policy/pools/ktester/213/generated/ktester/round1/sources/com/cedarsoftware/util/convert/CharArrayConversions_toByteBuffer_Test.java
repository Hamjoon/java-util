package com.cedarsoftware.util.convert;

import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CharArrayConversions_toByteBuffer_Test {

    /**
     * Converter used for all tests – created once because its configuration is immutable.
     */
    private static Converter converter;

    /**
     * Simple {@link CharSequence} implementation used for the “custom CharSequence”
     * edge‑case.
     */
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

    //     @BeforeAll
    static void setupBeforeAll() {
        // Create a mock Converter that returns a mock ConverterOptions with UTF‑8 charset.
        converter = mock(Converter.class);
        ConverterOptions mockOptions = mock(ConverterOptions.class);
        when(converter.getOptions()).thenReturn(mockOptions);
        when(mockOptions.getCharset()).thenReturn(StandardCharsets.UTF_8);
    }

    //     @AfterAll
    static void teardownAfterAll() {
        converter = null;
    }

    /**
     * Convert the supplied {@code source} object to a {@link CharBuffer}.
     *
     * @param source   the object to be converted; must not be {@code null}
     * @param converter the {@link Converter} providing charset information; must not be {@code null}
     * @return a {@link CharBuffer} representing the characters of {@code source}
     * @throws NullPointerException if {@code source} or {@code converter} is {@code null}
     * @throws RuntimeException     if the source type is not supported
     */
    public static CharBuffer toCharBuffer(Object source, Converter converter) {
        if (source == null)
            throw new NullPointerException("source is null");
        if (converter == null)
            throw new NullPointerException("converter is null");
        // Direct CharBuffer – duplicate to avoid mutating the original buffer's position/limit.
        if (source instanceof CharBuffer) {
            return ((CharBuffer) source).duplicate();
        }
        // char[]
        if (source instanceof char[]) {
            return CharBuffer.wrap((char[]) source);
        }
        // CharSequence (covers String, StringBuilder, StringBuffer, custom implementations, etc.)
        if (source instanceof CharSequence) {
            // CharSequence may be a StringBuilder, StringBuffer, or any custom implementation.
            // Converting to a String first guarantees a proper immutable backing array.
            return CharBuffer.wrap(source.toString());
        }
        // Anything else is not a character based source.
        throw new RuntimeException("Unsupported source type for CharArrayConversions: " + source.getClass().getName());
    }

    /**
     * Encode the supplied {@code source} object into a {@link ByteBuffer} using the charset
     * configured in the supplied {@link Converter}.
     *
     * @param source    the object to be encoded; must be a supported character source
     * @param converter the {@link Converter} that supplies the charset; must not be {@code null}
     * @return a {@link ByteBuffer} containing the encoded bytes
     * @throws NullPointerException if {@code source} or {@code converter} is {@code null}
     * @throws RuntimeException     if the converter's options or charset are {@code null},
     *                               or if the source type is unsupported
     */
    public static ByteBuffer toByteBuffer(Object source, Converter converter) {
        // Validate converter and its options early so we can give a clear exception.
        if (converter == null)
            throw new NullPointerException("converter is null");
        ConverterOptions options = converter.getOptions();
        if (options == null)
            throw new NullPointerException("converter.getOptions() returned null");
        Charset charset = options.getCharset();
        if (charset == null)
            throw new RuntimeException("ConverterOptions.getCharset() returned null");
        // Convert the source to a CharBuffer (may throw NPE or RuntimeException as documented).
        CharBuffer charBuffer = toCharBuffer(source, converter);
        // Encode the characters that are remaining in the CharBuffer.
        return charset.encode(charBuffer);
    }

    /**
     * Helper that compares the content of a {@link ByteBuffer} with the expected byte array.
     */
    private static void assertByteBufferEquals(byte[] expected, ByteBuffer actual) {
        assertNotNull(actual, "ByteBuffer should not be null");
        // Ensure the buffer is ready for reading
        actual.rewind();
        byte[] actualBytes = new byte[actual.remaining()];
        actual.get(actualBytes);
        assertArrayEquals(expected, actualBytes, () -> "ByteBuffer content does not match expected bytes: " + new String(actualBytes, converter.getOptions().getCharset()));
    }

    /**
     * Creates a mock {@link Converter} that returns a {@link ConverterOptions}
     *  whose {@code getCharset()} returns the supplied {@code charset}.
     */
    private static Converter mockConverterWithCharset(Charset charset) {
        Converter mockConverter = mock(Converter.class);
        ConverterOptions mockOptions = mock(ConverterOptions.class);
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        when(mockOptions.getCharset()).thenReturn(charset);
        return mockConverter;
    }

    /**
     * Creates a mock {@link Converter} whose {@code getOptions()} returns {@code null}.
     */
    private static Converter mockConverterWithNullOptions() {
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.getOptions()).thenReturn(null);
        return mockConverter;
    }

    /**
     * Creates a mock {@link Converter} whose {@code getOptions()} returns an options object
     *  that returns {@code null} for {@code getCharset()}.
     */
    private static Converter mockConverterWithNullCharset() {
        Converter mockConverter = mock(Converter.class);
        ConverterOptions mockOptions = mock(ConverterOptions.class);
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        when(mockOptions.getCharset()).thenReturn(null);
        return mockConverter;
    }

    @Test
    void toByteBuffer_WithString_ReturnsEncodedBuffer() {
        String source = "Hello, 世界";
        Charset charset = converter.getOptions().getCharset();
        byte[] expected = source.getBytes(charset);
        ByteBuffer result = CharArrayConversions.toByteBuffer(source, converter);
        assertByteBufferEquals(expected, result);
    }

    @Test
    void toByteBuffer_WithCharArray_ReturnsEncodedBuffer() {
        char[] source = new char[] { 'J', 'a', 'v', 'a' };
        Charset charset = converter.getOptions().getCharset();
        byte[] expected = new String(source).getBytes(charset);
        ByteBuffer result = CharArrayConversions.toByteBuffer(source, converter);
        assertByteBufferEquals(expected, result);
    }

    @Test
    void toByteBuffer_WithCharBuffer_ReturnsEncodedBuffer() {
        CharBuffer source = CharBuffer.wrap("buffer-test");
        Charset charset = converter.getOptions().getCharset();
        byte[] expected = source.toString().getBytes(charset);
        ByteBuffer result = CharArrayConversions.toByteBuffer(source, converter);
        assertByteBufferEquals(expected, result);
    }

    @Test
    void toByteBuffer_WithNull_ThrowsNullPointerException() {
        Object source = null;
        assertThrows(NullPointerException.class, () -> CharArrayConversions.toByteBuffer(source, converter), "Passing null should result in NPE");
    }

    @Test
    void toByteBuffer_WithString_Utf8() {
        String source = "Hello World";
        Converter conv = mockConverterWithCharset(StandardCharsets.UTF_8);
        byte[] expected = source.getBytes(StandardCharsets.UTF_8);
        ByteBuffer result = CharArrayConversions.toByteBuffer(source, conv);
        assertByteBufferEquals(expected, result);
    }

    @Test
    void toByteBuffer_WithCharArray_Utf8() {
        char[] source = new char[] { 'J', 'a', 'v', 'a' };
        Converter conv = mockConverterWithCharset(StandardCharsets.UTF_8);
        byte[] expected = new String(source).getBytes(StandardCharsets.UTF_8);
        ByteBuffer result = CharArrayConversions.toByteBuffer(source, conv);
        assertByteBufferEquals(expected, result);
    }

    @Test
    void toByteBuffer_WithCharBuffer_Utf8() {
        CharBuffer source = CharBuffer.wrap("Buffer");
        Converter conv = mockConverterWithCharset(StandardCharsets.UTF_8);
        byte[] expected = source.toString().getBytes(StandardCharsets.UTF_8);
        ByteBuffer result = CharArrayConversions.toByteBuffer(source, conv);
        assertByteBufferEquals(expected, result);
    }

    @Test
    void toByteBuffer_WithString_Utf16() {
        String source = "ÄÖÜ";
        Converter conv = mockConverterWithCharset(StandardCharsets.UTF_16);
        byte[] expected = source.getBytes(StandardCharsets.UTF_16);
        ByteBuffer result = CharArrayConversions.toByteBuffer(source, conv);
        assertByteBufferEquals(expected, result);
    }

    @Test
    void toByteBuffer_WithStringBuilder_Utf16() {
        StringBuilder source = new StringBuilder("SB");
        Converter conv = mockConverterWithCharset(StandardCharsets.UTF_16);
        byte[] expected = source.toString().getBytes(StandardCharsets.UTF_16);
        ByteBuffer result = CharArrayConversions.toByteBuffer(source, conv);
        assertByteBufferEquals(expected, result);
    }

    @Test
    void toByteBuffer_WithEmptyString_ReturnsEmptyBuffer() {
        String source = "";
        Converter conv = mockConverterWithCharset(StandardCharsets.UTF_8);
        byte[] expected = source.getBytes(StandardCharsets.UTF_8);
        ByteBuffer result = CharArrayConversions.toByteBuffer(source, conv);
        assertByteBufferEquals(expected, result);
        assertEquals(0, result.remaining(), "ByteBuffer should have zero remaining bytes");
    }

    @Test
    void toByteBuffer_WithEmptyCharArray_ReturnsEmptyBuffer() {
        char[] source = new char[0];
        Converter conv = mockConverterWithCharset(StandardCharsets.UTF_8);
        byte[] expected = new String(source).getBytes(StandardCharsets.UTF_8);
        ByteBuffer result = CharArrayConversions.toByteBuffer(source, conv);
        assertByteBufferEquals(expected, result);
        assertEquals(0, result.remaining());
    }

    @Test
    void toByteBuffer_WithEmptyCharBuffer_ReturnsEmptyBuffer() {
        CharBuffer source = CharBuffer.allocate(0);
        Converter conv = mockConverterWithCharset(StandardCharsets.UTF_8);
        byte[] expected = new byte[0];
        ByteBuffer result = CharArrayConversions.toByteBuffer(source, conv);
        assertByteBufferEquals(expected, result);
        assertEquals(0, result.remaining());
    }

    @Test
    void toByteBuffer_WithPositionedCharBuffer_EncodesRemainingOnly() {
        CharBuffer source = CharBuffer.wrap("prefixHelloWorldsuffix");
        // after "prefix"
        source.position(6);
        // before "suffix"
        source.limit(16);
        String expectedString = source.subSequence(source.position(), source.limit()).toString();
        Converter conv = mockConverterWithCharset(StandardCharsets.UTF_8);
        byte[] expected = expectedString.getBytes(StandardCharsets.UTF_8);
        ByteBuffer result = CharArrayConversions.toByteBuffer(source, conv);
        assertByteBufferEquals(expected, result);
    }

    @Test
    void toByteBuffer_WithCustomCharSequence_Utf8() {
        MyCharSequence source = new MyCharSequence("CustomSeq");
        Converter conv = mockConverterWithCharset(StandardCharsets.UTF_8);
        byte[] expected = source.toString().getBytes(StandardCharsets.UTF_8);
        ByteBuffer result = CharArrayConversions.toByteBuffer(source, conv);
        assertByteBufferEquals(expected, result);
    }

    @Test
    void toByteBuffer_WithEmoji_Utf8() {
        String source = "😀";
        Converter conv = mockConverterWithCharset(StandardCharsets.UTF_8);
        byte[] expected = source.getBytes(StandardCharsets.UTF_8);
        ByteBuffer result = CharArrayConversions.toByteBuffer(source, conv);
        assertByteBufferEquals(expected, result);
    }

    @Test
    void toByteBuffer_WithEmoji_Utf16BE() {
        String source = "😀";
        Converter conv = mockConverterWithCharset(StandardCharsets.UTF_16BE);
        byte[] expected = source.getBytes(StandardCharsets.UTF_16BE);
        ByteBuffer result = CharArrayConversions.toByteBuffer(source, conv);
        assertByteBufferEquals(expected, result);
    }

    @Test
    void toByteBuffer_WithNullSource_ThrowsNullPointerException() {
        Object source = null;
        Converter conv = mockConverterWithCharset(StandardCharsets.UTF_8);
        assertThrows(NullPointerException.class, () -> CharArrayConversions.toByteBuffer(source, conv), "Passing null should result in NPE");
    }

    @Test
    void toByteBuffer_WithUnsupportedType_ThrowsException() {
        Integer source = 12345;
        Converter conv = mockConverterWithCharset(StandardCharsets.UTF_8);
        assertThrows(RuntimeException.class, () -> CharArrayConversions.toByteBuffer(source, conv), "Unsupported source type should cause a runtime conversion exception");
    }

    @Test
    void toByteBuffer_WithNullConverter_ThrowsNullPointerException() {
        String source = "test";
        assertThrows(NullPointerException.class, () -> CharArrayConversions.toByteBuffer(source, null), "Null converter should cause NPE");
    }

    @Test
    void toByteBuffer_WithConverterOptionsReturningNullCharset_ThrowsException() {
        String source = "sample";
        Converter conv = mockConverterWithNullCharset();
        assertThrows(RuntimeException.class, () -> CharArrayConversions.toByteBuffer(source, conv), "Null charset should cause an exception during encoding");
    }

    @Test
    void toByteBuffer_WithConverterReturningNullOptions_ThrowsNullPointerException() {
        String source = "sample";
        Converter conv = mockConverterWithNullOptions();
        assertThrows(NullPointerException.class, () -> CharArrayConversions.toByteBuffer(source, conv), "Null options should cause NPE when getCharset() is invoked");
    }
}
