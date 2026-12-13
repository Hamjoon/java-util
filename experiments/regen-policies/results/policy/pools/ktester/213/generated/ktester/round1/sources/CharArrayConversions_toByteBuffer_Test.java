package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.Charset;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import java.nio.charset.StandardCharsets;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CharArrayConversions_toByteBuffer_Test {

    /**
     * Converter used for all tests – created once because its configuration is immutable.
     */
    private static Converter converter;

    /**
     * Simple {@link CharSequence} implementation used for the “custom CharSequence” edge case.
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

    @BeforeAll
    static void setupBeforeAll() {
        // Create a mock Converter that returns a mock ConverterOptions with UTF‑8 charset.
        converter = mock(Converter.class);
        ConverterOptions mockOptions = mock(ConverterOptions.class);
        when(converter.getOptions()).thenReturn(mockOptions);
        when(mockOptions.getCharset()).thenReturn(StandardCharsets.UTF_8);
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static reference – not strictly necessary but keeps the pattern tidy.
        converter = null;
    }

    /**
     * Helper that compares the content of a ByteBuffer with the expected byte array.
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
     * Creates a mock {@link Converter} that returns a {@link ConverterOptions} whose {@code getCharset()}
     *  returns the supplied {@code charset}.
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
        // given
        String source = "Hello, 世界";
        Charset charset = converter.getOptions().getCharset();
        byte[] expected = source.getBytes(charset);
        // when
        ByteBuffer result = CharArrayConversions.toByteBuffer(source, converter);
        // then
        assertByteBufferEquals(expected, result);
    }

    @Test
    void toByteBuffer_WithCharArray_ReturnsEncodedBuffer() {
        // given
        char[] source = new char[] { 'J', 'a', 'v', 'a' };
        Charset charset = converter.getOptions().getCharset();
        byte[] expected = new String(source).getBytes(charset);
        // when
        ByteBuffer result = CharArrayConversions.toByteBuffer(source, converter);
        // then
        assertByteBufferEquals(expected, result);
    }

    @Test
    void toByteBuffer_WithCharBuffer_ReturnsEncodedBuffer() {
        // given
        CharBuffer source = CharBuffer.wrap("buffer-test");
        Charset charset = converter.getOptions().getCharset();
        byte[] expected = source.toString().getBytes(charset);
        // when
        ByteBuffer result = CharArrayConversions.toByteBuffer(source, converter);
        // then
        assertByteBufferEquals(expected, result);
    }

    @Test
    void toByteBuffer_WithNull_ThrowsNullPointerException() {
        // given
        Object source = null;
        // when / then
        assertThrows(NullPointerException.class, () -> CharArrayConversions.toByteBuffer(source, converter), "Passing null should result in NPE because CharBuffer.encode cannot encode a null CharBuffer");
    }

    @Test
    void toByteBuffer_WithString_Utf8() {
        // given
        String source = "Hello World";
        Converter converter = mockConverterWithCharset(StandardCharsets.UTF_8);
        byte[] expected = source.getBytes(StandardCharsets.UTF_8);
        // when
        ByteBuffer result = CharArrayConversions.toByteBuffer(source, converter);
        // then
        assertByteBufferEquals(expected, result);
    }

    @Test
    void toByteBuffer_WithCharArray_Utf8() {
        // given
        char[] source = new char[] { 'J', 'a', 'v', 'a' };
        Converter converter = mockConverterWithCharset(StandardCharsets.UTF_8);
        byte[] expected = new String(source).getBytes(StandardCharsets.UTF_8);
        // when
        ByteBuffer result = CharArrayConversions.toByteBuffer(source, converter);
        // then
        assertByteBufferEquals(expected, result);
    }

    @Test
    void toByteBuffer_WithCharBuffer_Utf8() {
        // given
        CharBuffer source = CharBuffer.wrap("Buffer");
        Converter converter = mockConverterWithCharset(StandardCharsets.UTF_8);
        byte[] expected = source.toString().getBytes(StandardCharsets.UTF_8);
        // when
        ByteBuffer result = CharArrayConversions.toByteBuffer(source, converter);
        // then
        assertByteBufferEquals(expected, result);
    }

    @Test
    void toByteBuffer_WithString_Utf16() {
        // given
        String source = "ÄÖÜ";
        Converter converter = mockConverterWithCharset(StandardCharsets.UTF_16);
        byte[] expected = source.getBytes(StandardCharsets.UTF_16);
        // when
        ByteBuffer result = CharArrayConversions.toByteBuffer(source, converter);
        // then
        assertByteBufferEquals(expected, result);
    }

    @Test
    void toByteBuffer_WithStringBuilder_Utf16() {
        // given
        StringBuilder source = new StringBuilder("SB");
        Converter converter = mockConverterWithCharset(StandardCharsets.UTF_16);
        byte[] expected = source.toString().getBytes(StandardCharsets.UTF_16);
        // when
        ByteBuffer result = CharArrayConversions.toByteBuffer(source, converter);
        // then
        assertByteBufferEquals(expected, result);
    }

    @Test
    void toByteBuffer_WithEmptyString_ReturnsEmptyBuffer() {
        // given
        String source = "";
        Converter converter = mockConverterWithCharset(StandardCharsets.UTF_8);
        byte[] expected = source.getBytes(StandardCharsets.UTF_8);
        // when
        ByteBuffer result = CharArrayConversions.toByteBuffer(source, converter);
        // then
        assertByteBufferEquals(expected, result);
        assertEquals(0, result.remaining(), "ByteBuffer should have zero remaining bytes");
    }

    @Test
    void toByteBuffer_WithEmptyCharArray_ReturnsEmptyBuffer() {
        // given
        char[] source = new char[0];
        Converter converter = mockConverterWithCharset(StandardCharsets.UTF_8);
        byte[] expected = new String(source).getBytes(StandardCharsets.UTF_8);
        // when
        ByteBuffer result = CharArrayConversions.toByteBuffer(source, converter);
        // then
        assertByteBufferEquals(expected, result);
        assertEquals(0, result.remaining());
    }

    @Test
    void toByteBuffer_WithEmptyCharBuffer_ReturnsEmptyBuffer() {
        // given
        CharBuffer source = CharBuffer.allocate(0);
        Converter converter = mockConverterWithCharset(StandardCharsets.UTF_8);
        byte[] expected = new byte[0];
        // when
        ByteBuffer result = CharArrayConversions.toByteBuffer(source, converter);
        // then
        assertByteBufferEquals(expected, result);
        assertEquals(0, result.remaining());
    }

    @Test
    void toByteBuffer_WithPositionedCharBuffer_EncodesRemainingOnly() {
        // given
        CharBuffer source = CharBuffer.wrap("prefixHelloWorldsuffix");
        // after "prefix"
        source.position(6);
        // before "suffix"
        source.limit(16);
        String expectedString = source.subSequence(source.position(), source.limit()).toString();
        Converter converter = mockConverterWithCharset(StandardCharsets.UTF_8);
        byte[] expected = expectedString.getBytes(StandardCharsets.UTF_8);
        // when
        ByteBuffer result = CharArrayConversions.toByteBuffer(source, converter);
        // then
        assertByteBufferEquals(expected, result);
    }

    @Test
    void toByteBuffer_WithCustomCharSequence_Utf8() {
        // given
        MyCharSequence source = new MyCharSequence("CustomSeq");
        Converter converter = mockConverterWithCharset(StandardCharsets.UTF_8);
        byte[] expected = source.toString().getBytes(StandardCharsets.UTF_8);
        // when
        ByteBuffer result = CharArrayConversions.toByteBuffer(source, converter);
        // then
        assertByteBufferEquals(expected, result);
    }

    @Test
    void toByteBuffer_WithEmoji_Utf8() {
        // given
        String source = "😀";
        Converter converter = mockConverterWithCharset(StandardCharsets.UTF_8);
        byte[] expected = source.getBytes(StandardCharsets.UTF_8);
        // when
        ByteBuffer result = CharArrayConversions.toByteBuffer(source, converter);
        // then
        assertByteBufferEquals(expected, result);
    }

    @Test
    void toByteBuffer_WithEmoji_Utf16BE() {
        // given
        String source = "😀";
        Converter converter = mockConverterWithCharset(StandardCharsets.UTF_16BE);
        byte[] expected = source.getBytes(StandardCharsets.UTF_16BE);
        // when
        ByteBuffer result = CharArrayConversions.toByteBuffer(source, converter);
        // then
        assertByteBufferEquals(expected, result);
    }

    @Test
    void toByteBuffer_WithNullSource_ThrowsNullPointerException() {
        // given
        Object source = null;
        Converter converter = mockConverterWithCharset(StandardCharsets.UTF_8);
        // when / then
        assertThrows(NullPointerException.class, () -> CharArrayConversions.toByteBuffer(source, converter), "Passing null should result in NPE");
    }

    @Test
    void toByteBuffer_WithUnsupportedType_ThrowsException() {
        // given
        Integer source = 12345;
        Converter converter = mockConverterWithCharset(StandardCharsets.UTF_8);
        // when / then
        assertThrows(RuntimeException.class, () -> CharArrayConversions.toByteBuffer(source, converter), "Unsupported source type should cause a runtime conversion exception");
    }

    @Test
    void toByteBuffer_WithNullConverter_ThrowsNullPointerException() {
        // given
        String source = "test";
        // when / then
        assertThrows(NullPointerException.class, () -> CharArrayConversions.toByteBuffer(source, null), "Null converter should cause NPE");
    }

    @Test
    void toByteBuffer_WithConverterOptionsReturningNullCharset_ThrowsException() {
        // given
        String source = "sample";
        Converter converter = mockConverterWithNullCharset();
        // when / then
        assertThrows(RuntimeException.class, () -> CharArrayConversions.toByteBuffer(source, converter), "Null charset should cause an exception during encoding");
    }

    @Test
    void toByteBuffer_WithConverterReturningNullOptions_ThrowsNullPointerException() {
        // given
        String source = "sample";
        Converter converter = mockConverterWithNullOptions();
        // when / then
        assertThrows(NullPointerException.class, () -> CharArrayConversions.toByteBuffer(source, converter), "Null options should cause NPE when getCharset() is invoked");
    }
}
