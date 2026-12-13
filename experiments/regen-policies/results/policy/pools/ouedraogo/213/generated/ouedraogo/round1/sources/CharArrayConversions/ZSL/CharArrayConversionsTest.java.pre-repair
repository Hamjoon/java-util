package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharArrayConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.util.Arrays;

import static org.junit.Assert.*;

public class CharArrayConversionsTest {

    /** Helper to create a default Converter instance. */
    private Converter createDefaultConverter() {
        // ConverterOptions is assumed to have a public no‑arg constructor.
        // The default charset (usually UTF‑8) is sufficient for the ASCII test data we use.
        return new Converter(new ConverterOptions());
    }

    @Test
    public void testToString_WithNormalCharacters() {
        char[] source = new char[]{'a', 'b', 'c'};
        Converter converter = createDefaultConverter();

        String result = CharArrayConversions.toString(source, converter);
        assertEquals("abc", result);
    }

    @Test
    public void testToString_WithEmptyArray() {
        char[] source = new char[0];
        Converter converter = createDefaultConverter();

        String result = CharArrayConversions.toString(source, converter);
        assertEquals("", result);
    }

    @Test(expected = NullPointerException.class)
    public void testToString_WithNull() {
        Converter converter = createDefaultConverter();
        CharArrayConversions.toString(null, converter);
    }

    @Test
    public void testToCharBuffer_ContentAndPosition() {
        char[] source = new char[]{'x', 'y', 'z'};
        Converter converter = createDefaultConverter();

        CharBuffer buffer = CharArrayConversions.toCharBuffer(source, converter);
        assertNotNull(buffer);
        assertEquals(source.length, buffer.remaining());

        // Verify each character
        for (int i = 0; i < source.length; i++) {
            assertEquals(source[i], buffer.get(i));
        }

        // Ensure the buffer's position is still at zero (wrap does not modify position)
        assertEquals(0, buffer.position());
    }

    @Test
    public void testToStringBuffer() {
        char[] source = new char[]{'h', 'e', 'l', 'l', 'o'};
        Converter converter = createDefaultConverter();

        StringBuffer sb = CharArrayConversions.toStringBuffer(source, converter);
        assertNotNull(sb);
        assertEquals("hello", sb.toString());
    }

    @Test
    public void testToStringBuilder() {
        char[] source = new char[]{'w', 'o', 'r', 'l', 'd'};
        Converter converter = createDefaultConverter();

        StringBuilder sb = CharArrayConversions.toStringBuilder(source, converter);
        assertNotNull(sb);
        assertEquals("world", sb.toString());
    }

    @Test
    public void testToByteBuffer_AsciiCharacters() {
        char[] source = new char[]{'a', 'b', 'c'};
        Converter converter = createDefaultConverter();

        ByteBuffer byteBuffer = CharArrayConversions.toByteBuffer(source, converter);
        assertNotNull(byteBuffer);
        assertEquals(source.length, byteBuffer.remaining());

        byte[] expected = new byte[]{'a', 'b', 'c'};
        byte[] actual = new byte[byteBuffer.remaining()];
        byteBuffer.get(actual);
        assertArrayEquals(expected, actual);
    }

    @Test
    public void testToByteArray_AsciiCharacters() {
        char[] source = new char[]{'J', 'U', 'N', 'I', 'T'};
        Converter converter = createDefaultConverter();

        byte[] bytes = CharArrayConversions.toByteArray(source, converter);
        assertNotNull(bytes);
        byte[] expected = new byte[]{'J', 'U', 'N', 'I', 'T'};
        assertArrayEquals(expected, bytes);
    }

    @Test
    public void testToByteArray_EmptyArray() {
        char[] source = new char[0];
        Converter converter = createDefaultConverter();

        byte[] bytes = CharArrayConversions.toByteArray(source, converter);
        assertNotNull(bytes);
        assertEquals(0, bytes.length);
    }

    @Test
    public void testToCharArray_CopiesContent() {
        char[] source = new char[]{'c', 'o', 'p', 'y'};
        Converter converter = createDefaultConverter();

        char[] copy = CharArrayConversions.toCharArray(source, converter);
        assertNotNull(copy);
        assertArrayEquals(source, copy);
        assertNotSame(source, copy); // Ensure a new array is returned
    }

    @Test
    public void testToCharArray_IndependenceFromSourceModification() {
        char[] source = new char[]{'i', 'n', 'i', 't'};
        Converter converter = createDefaultConverter();

        char[] copy = CharArrayConversions.toCharArray(source, converter);
        // Modify original after conversion
        source[0] = 'X';
        source[1] = 'Y';

        // Copy should remain unchanged
        char[] expected = new char[]{'i', 'n', 'i', 't'};
        assertArrayEquals(expected, copy);
    }

    @Test
    public void testToCharArray_EmptyArray() {
        char[] source = new char[0];
        Converter converter = createDefaultConverter();

        char[] copy = CharArrayConversions.toCharArray(source, converter);
        assertNotNull(copy);
        assertEquals(0, copy.length);
    }

    @Test(expected = NullPointerException.class)
    public void testToCharArray_WithNull() {
        Converter converter = createDefaultConverter();
        CharArrayConversions.toCharArray(null, converter);
    }
}
