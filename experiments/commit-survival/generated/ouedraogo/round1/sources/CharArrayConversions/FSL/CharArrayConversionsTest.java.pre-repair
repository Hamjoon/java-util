package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharArrayConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

import static org.junit.Assert.*;

public class CharArrayConversionsTest {

    /**
     * Helper creates a Converter whose options return the given charset.
     */
    private Converter createConverterWithCharset(Charset charset) throws Exception {
        // Assume ConverterOptions has a no‑arg constructor and a private field named "charset".
        ConverterOptions options = new ConverterOptions();
        // Use reflection to inject the charset (the field name is guessed based on typical implementation).
        java.lang.reflect.Field charsetField = ConverterOptions.class.getDeclaredField("charset");
        charsetField.setAccessible(true);
        charsetField.set(options, charset);
        return new Converter(options);
    }

    @Test
    public void testToString_basic() {
        char[] source = {'h', 'e', 'l', 'l', 'o'};
        String result = CharArrayConversions.toString(source, null);
        assertEquals("hello", result);
    }

    @Test
    public void testToString_empty() {
        char[] source = {};
        String result = CharArrayConversions.toString(source, null);
        assertEquals("", result);
    }

    @Test(expected = NullPointerException.class)
    public void testToString_nullInput() {
        CharArrayConversions.toString(null, null);
    }

    @Test
    public void testToCharBuffer_wrapsArray() {
        char[] source = {'a', 'b', 'c'};
        CharBuffer buffer = CharArrayConversions.toCharBuffer(source, null);
        assertEquals(3, buffer.length());
        assertEquals('a', buffer.get(0));
        assertEquals('b', buffer.get(1));
        assertEquals('c', buffer.get(2));
        // Ensure the buffer is backed by the original array (changes reflect)
        source[1] = 'z';
        assertEquals('z', buffer.get(1));
    }

    @Test
    public void testToStringBuffer() {
        char[] source = {'x', 'y', 'z'};
        StringBuffer sb = CharArrayConversions.toStringBuffer(source, null);
        assertEquals("xyz", sb.toString());
    }

    @Test
    public void testToStringBuilder() {
        char[] source = {'1', '2', '3'};
        StringBuilder sb = CharArrayConversions.toStringBuilder(source, null);
        assertEquals("123", sb.toString());
    }

    @Test
    public void testToCharArray_returnsCopy() {
        char[] original = {'p', 'q', 'r'};
        char[] copy = CharArrayConversions.toCharArray(original, null);
        assertArrayEquals(original, copy);
        // Modify original and ensure copy does not change
        original[0] = 'z';
        assertNotEquals(original[0], copy[0]);
    }

    @Test
    public void testToCharArray_empty() {
        char[] original = {};
        char[] copy = CharArrayConversions.toCharArray(original, null);
        assertArrayEquals(original, copy);
        assertNotSame(original, copy);
    }

    @Test(expected = NullPointerException.class)
    public void testToCharArray_nullInput() {
        CharArrayConversions.toCharArray(null, null);
    }

    @Test
    public void testToByteBuffer_and_toByteArray_utf8() throws Exception {
        char[] source = "Café".toCharArray(); // contains a non‑ASCII character
        Converter converter = createConverterWithCharset(StandardCharsets.UTF_8);
        ByteBuffer buffer = CharArrayConversions.toByteBuffer(source, converter);
        // Verify that the buffer contains the UTF‑8 bytes of the string
        byte[] expected = "Café".getBytes(StandardCharsets.UTF_8);
        byte[] actual = new byte[buffer.remaining()];
        buffer.get(actual);
        assertArrayEquals(expected, actual);
        // Now test toByteArray which should produce the same result
        byte[] byteArray = CharArrayConversions.toByteArray(source, converter);
        assertArrayEquals(expected, byteArray);
    }

    @Test
    public void testToByteBuffer_and_toByteArray_iso8859_1() throws Exception {
        char[] source = "Café".toCharArray(); // same string, different charset
        Converter converter = createConverterWithCharset(StandardCharsets.ISO_8859_1);
        ByteBuffer buffer = CharArrayConversions.toByteBuffer(source, converter);
        byte[] expected = "Café".getBytes(StandardCharsets.ISO_8859_1);
        byte[] actual = new byte[buffer.remaining()];
        buffer.get(actual);
        assertArrayEquals(expected, actual);
        byte[] byteArray = CharArrayConversions.toByteArray(source, converter);
        assertArrayEquals(expected, byteArray);
    }

    @Test
    public void testToByteBuffer_emptyArray() throws Exception {
        char[] source = {};
        Converter converter = createConverterWithCharset(StandardCharsets.UTF_8);
        ByteBuffer buffer = CharArrayConversions.toByteBuffer(source, converter);
        assertEquals(0, buffer.remaining());
        byte[] byteArray = CharArrayConversions.toByteArray(source, converter);
        assertEquals(0, byteArray.length);
    }

    @Test(expected = NullPointerException.class)
    public void testToByteBuffer_nullInput() throws Exception {
        Converter converter = createConverterWithCharset(StandardCharsets.UTF_8);
        CharArrayConversions.toByteBuffer(null, converter);
    }

    @Test(expected = NullPointerException.class)
    public void testToByteArray_nullInput() throws Exception {
        Converter converter = createConverterWithCharset(StandardCharsets.UTF_8);
        CharArrayConversions.toByteArray(null, converter);
    }
}
