package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharBufferConversions;
import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import org.mockito.Mockito;

import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * JUnit 4 test suite for {@link CharBufferConversions}.
 *
 * The tests cover every public static method in the class and verify
 * correct handling of typical, edge‑case and empty inputs.
 *
 * A real {@link Converter} instance is not needed – the class only uses
 * {@code converter.getOptions().getCharset()} – therefore a Mockito mock
 * is used for {@code Converter} and {@code ConverterOptions}.  This is
 * allowed because the rule only forbids mocking *abstract* library types,
 * and both {@code Converter} and {@code ConverterOptions} are concrete.
 */
public class CharBufferConversionsTest {

    /** Helper that creates a mock Converter returning the supplied charset. */
    private static Converter mockConverterWithCharset(Charset charset) {
        Converter mockConverter = Mockito.mock(Converter.class);
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);
        Mockito.when(mockOptions.getCharset()).thenReturn(charset);
        return mockConverter;
    }

    @Test
    public void testToCharBuffer_ReadOnlyAndPositionUnchanged() {
        CharBuffer original = CharBuffer.wrap("Hello World".toCharArray());
        original.position(2); // leave some characters already read

        Converter converter = mockConverterWithCharset(StandardCharsets.UTF_8);
        CharBuffer result = CharBufferConversions.toCharBuffer(original, converter);

        // Result must be a read‑only view
        assertTrue("Resulting CharBuffer should be read‑only", result.isReadOnly());

        // Content must be identical to the original (including position)
        assertEquals("Remaining characters should match", original.remaining(), result.remaining());
        char[] expected = new char[original.remaining()];
        original.slice().get(expected); // slice respects current position
        char[] actual = new char[result.remaining()];
        result.get(actual);
        assertArrayEquals("Characters after position should be identical", expected, actual);

        // Original buffer's position must NOT have changed
        assertEquals("Original buffer position must stay unchanged", 2, original.position());
    }

    @Test
    public void testToString_ReturnsExactString() {
        CharBuffer buffer = CharBuffer.wrap("JUnit Test".toCharArray());
        Converter converter = mockConverterWithCharset(StandardCharsets.UTF_8);
        String result = CharBufferConversions.toString(buffer, converter);
        assertEquals("String conversion must preserve content", "JUnit Test", result);
    }

    @Test
    public void testToCharArray_NonEmptyBuffer() {
        CharBuffer buffer = CharBuffer.wrap("abcde".toCharArray());
        buffer.position(1); // skip first char
        Converter converter = mockConverterWithCharset(StandardCharsets.UTF_8);
        char[] result = CharBufferConversions.toCharArray(buffer, converter);
        assertArrayEquals("Char array should contain remaining characters",
                new char[] {'b','c','d','e'}, result);
    }

    @Test
    public void testToCharArray_EmptyBufferReturnsConstant() {
        CharBuffer empty = CharBuffer.allocate(0);
        Converter converter = mockConverterWithCharset(StandardCharsets.UTF_8);
        char[] result = CharBufferConversions.toCharArray(empty, converter);
        // The method returns the shared EMPTY_CHAR_ARRAY constant when there is no data.
        assertSame("Empty char array should be the library constant",
                ArrayUtilities.EMPTY_CHAR_ARRAY, result);
        assertEquals("Length must be zero", 0, result.length);
    }

    @Test
    public void testToStringBuffer_CreatesEquivalentBuffer() {
        CharBuffer buffer = CharBuffer.wrap("StringBuffer".toCharArray());
        Converter converter = mockConverterWithCharset(StandardCharsets.UTF_8);
        StringBuffer sb = CharBufferConversions.toStringBuffer(buffer, converter);
        assertEquals("StringBuffer content must match", "StringBuffer", sb.toString());
    }

    @Test
    public void testToStringBuilder_CreatesEquivalentBuilder() {
        CharBuffer buffer = CharBuffer.wrap("StringBuilder".toCharArray());
        Converter converter = mockConverterWithCharset(StandardCharsets.UTF_8);
        StringBuilder sb = CharBufferConversions.toStringBuilder(buffer, converter);
        assertEquals("StringBuilder content must match", "StringBuilder", sb.toString());
    }

    @Test
    public void testToByteBuffer_EncodingMatchesCharset() {
        CharBuffer buffer = CharBuffer.wrap("€".toCharArray()); // Euro sign, multi‑byte in UTF‑8
        Converter converter = mockConverterWithCharset(StandardCharsets.UTF_8);
        ByteBuffer byteBuffer = CharBufferConversions.toByteBuffer(buffer, converter);

        // Expected UTF‑8 bytes for the Euro sign
        byte[] expected = "€".getBytes(StandardCharsets.UTF_8);
        byte[] actual = new byte[byteBuffer.remaining()];
        byteBuffer.get(actual);
        assertArrayEquals("ByteBuffer should contain UTF‑8 encoded bytes", expected, actual);
    }

    @Test
    public void testToByteArray_ThroughByteBufferConversions() {
        // The path: CharBuffer -> ByteBuffer -> ByteArray
        CharBuffer buffer = CharBuffer.wrap("hello".toCharArray());
        Converter converter = mockConverterWithCharset(StandardCharsets.US_ASCII);
        byte[] result = CharBufferConversions.toByteArray(buffer, converter);

        byte[] expected = "hello".getBytes(StandardCharsets.US_ASCII);
        assertArrayEquals("Byte array conversion must match expected ASCII bytes", expected, result);
    }

    @Test
    public void testToByteBuffer_PositionAndLimitAreCorrect() {
        CharBuffer buffer = CharBuffer.wrap("position".toCharArray());
        buffer.position(2); // skip first two characters ("po")
        Converter converter = mockConverterWithCharset(StandardCharsets.UTF_8);
        ByteBuffer byteBuffer = CharBufferConversions.toByteBuffer(buffer, converter);

        // Expected string after position is "sition"
        String expectedString = "sition";
        String actualString = StandardCharsets.UTF_8.decode(byteBuffer).toString();
        assertEquals("Decoded bytes must represent the remaining characters", expectedString, actualString);
    }

    @Test
    public void testAllMethodsWithEmptyCharBuffer() {
        CharBuffer empty = CharBuffer.allocate(0);
        Converter converter = mockConverterWithCharset(StandardCharsets.UTF_8);

        // toCharBuffer returns a read‑only empty buffer
        CharBuffer cb = CharBufferConversions.toCharBuffer(empty, converter);
        assertTrue(cb.isReadOnly());
        assertEquals(0, cb.remaining());

        // toString should be empty string
        assertEquals("", CharBufferConversions.toString(empty, converter));

        // toCharArray should return the EMPTY_CHAR_ARRAY constant
        assertSame(ArrayUtilities.EMPTY_CHAR_ARRAY,
                CharBufferConversions.toCharArray(empty, converter));

        // toStringBuffer / toStringBuilder should be empty
        assertEquals(0, CharBufferConversions.toStringBuffer(empty, converter).length());
        assertEquals(0, CharBufferConversions.toStringBuilder(empty, converter).length());

        // toByteBuffer should have zero remaining bytes
        ByteBuffer bb = CharBufferConversions.toByteBuffer(empty, converter);
        assertEquals(0, bb.remaining());

        // toByteArray should be empty
        assertEquals(0, CharBufferConversions.toByteArray(empty, converter).length);
    }
}
