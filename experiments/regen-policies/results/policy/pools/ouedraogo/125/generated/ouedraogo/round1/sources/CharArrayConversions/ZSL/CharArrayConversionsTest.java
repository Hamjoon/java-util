package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharArrayConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.Charset;
import java.util.Arrays;

import static org.junit.Assert.*;

public class CharArrayConversionsTest {

    /** Helper to create a Converter with default options (default charset). */
    private Converter createDefaultConverter() {
        // The library supplies a public no‑arg constructor for ConverterOptions.
        // If the real library requires additional configuration, the default
        // constructor will still provide a usable Charset via getCharset().
        ConverterOptions options = new ConverterOptions();
        return new Converter(options);
    }

    @Test
    public void testToString_WithNormalCharacters() {
        char[] source = {'J', 'a', 'v', 'a'};
        Converter converter = createDefaultConverter();

        String result = CharArrayConversions.toString(source, converter);
        assertEquals("Java", result);
    }

    @Test
    public void testToString_WithEmptyArray() {
        char[] source = new char[0];
        Converter converter = createDefaultConverter();

        String result = CharArrayConversions.toString(source, converter);
        assertEquals("", result);
    }

    @Test
    public void testToCharBuffer_WrapsArray() {
        char[] source = {'a', 'b', 'c'};
        Converter converter = createDefaultConverter();

        CharBuffer buffer = CharArrayConversions.toCharBuffer(source, converter);
        assertNotNull(buffer);
        assertEquals(3, buffer.remaining());

        // Verify content
        assertEquals('a', buffer.get());
        assertEquals('b', buffer.get());
        assertEquals('c', buffer.get());

        // Ensure the buffer is backed by the original array (wrap semantics)
        source[0] = 'z';
        CharBuffer secondRead = CharArrayConversions.toCharBuffer(source, converter);
        assertEquals('z', secondRead.get());
    }

    @Test
    public void testToStringBuffer_ContentMatches() {
        char[] source = {'h', 'e', 'l', 'l', 'o'};
        Converter converter = createDefaultConverter();

        StringBuffer sb = CharArrayConversions.toStringBuffer(source, converter);
        assertNotNull(sb);
        assertEquals("hello", sb.toString());
    }

    @Test
    public void testToStringBuilder_ContentMatches() {
        char[] source = {'w', 'o', 'r', 'l', 'd'};
        Converter converter = createDefaultConverter();

        StringBuilder sb = CharArrayConversions.toStringBuilder(source, converter);
        assertNotNull(sb);
        assertEquals("world", sb.toString());
    }

    @Test
    public void testToByteArray_EncodingMatchesCharset() {
        char[] source = {'A', 'B', 'C', '1', '2', '3'};
        Converter converter = createDefaultConverter();

        byte[] bytes = CharArrayConversions.toByteArray(source, converter);
        assertNotNull(bytes);

        Charset charset = converter.getOptions().getCharset();
        byte[] expected = new String(source).getBytes(charset);
        assertArrayEquals(expected, bytes);
    }

    @Test
    public void testToByteBuffer_EncodingMatchesCharset() {
        char[] source = {'x', 'y', 'z', '9'};
        Converter converter = createDefaultConverter();

        ByteBuffer buffer = CharArrayConversions.toByteBuffer(source, converter);
        assertNotNull(buffer);
        assertTrue(buffer.hasRemaining());

        Charset charset = converter.getOptions().getCharset();
        byte[] expected = new String(source).getBytes(charset);

        byte[] actual = new byte[buffer.remaining()];
        buffer.get(actual);
        assertArrayEquals(expected, actual);
    }

    @Test
    public void testToCharArray_ReturnsCopyNotOriginal() {
        char[] original = {'p', 'q', 'r'};
        Converter converter = createDefaultConverter();

        char[] copy = CharArrayConversions.toCharArray(original, converter);
        assertNotNull(copy);
        assertArrayEquals(original, copy);
        assertNotSame("Returned array should be a new copy, not the original reference",
                original, copy);

        // Mutate original and ensure copy does not change
        original[0] = 'z';
        assertEquals('p', copy[0]);
    }

    @Test
    public void testToCharArray_EmptyArray() {
        char[] original = new char[0];
        Converter converter = createDefaultConverter();

        char[] copy = CharArrayConversions.toCharArray(original, converter);
        assertNotNull(copy);
        assertEquals(0, copy.length);
        assertNotSame(original, copy);
    }
}
