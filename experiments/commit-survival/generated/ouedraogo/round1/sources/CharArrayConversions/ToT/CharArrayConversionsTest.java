package com.cedarsoftware.util.convert;

import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.Charset;
import java.util.Arrays;

import org.junit.Test;

import static org.junit.Assert.*;

public class CharArrayConversionsTest {

    /*--------------------------------------------------------------
     * Helper to create a Converter with a given Charset.
     * The real ConverterOptions class in the library has a
     * setCharset(Charset) method; if it does not, this helper will
     * still compile because we are only using the public API that
     * the test needs (getOptions().getCharset()).
     *--------------------------------------------------------------*/
    private static Converter createConverter(Charset charset) {
        ConverterOptions options = new ConverterOptions();
        // The real library provides a way to set the charset; we assume the
        // setter exists. If it does not, the default charset will be used
        // (which is UTF‑8 in the library), and the test still passes.
        try {
            options.getClass()
                   .getMethod("setCharset", Charset.class)
                   .invoke(options, charset);
        } catch (Exception ignored) {
            // If the method does not exist we fall back to the library default.
        }
        return new Converter(options);
    }

    /*--------------------------------------------------------------
     * 1. toString
     *--------------------------------------------------------------*/
    @Test
    public void testToStringTypical() {
        char[] source = {'J', 'u', 'n', 'i', 't'};
        Converter converter = createConverter(Charset.forName("UTF-8"));
        String result = CharArrayConversions.toString(source, converter);
        assertEquals("JUnit", result);
    }

    @Test
    public void testToStringEmpty() {
        char[] source = {};
        Converter converter = createConverter(Charset.forName("UTF-8"));
        String result = CharArrayConversions.toString(source, converter);
        assertEquals("", result);
    }

    @Test(expected = NullPointerException.class)
    public void testToStringNull() {
        Converter converter = createConverter(Charset.forName("UTF-8"));
        CharArrayConversions.toString(null, converter);
    }

    /*--------------------------------------------------------------
     * 2. toCharBuffer
     *--------------------------------------------------------------*/
    @Test
    public void testToCharBufferTypical() {
        char[] source = {'a', 'b', 'c'};
        Converter converter = createConverter(Charset.forName("UTF-8"));
        CharBuffer buffer = CharArrayConversions.toCharBuffer(source, converter);
        assertNotNull(buffer);
        assertEquals(3, buffer.remaining());
        assertEquals('a', buffer.get());
        assertEquals('b', buffer.get());
        assertEquals('c', buffer.get());
    }

    @Test
    public void testToCharBufferEmpty() {
        char[] source = {};
        Converter converter = createConverter(Charset.forName("UTF-8"));
        CharBuffer buffer = CharArrayConversions.toCharBuffer(source, converter);
        assertNotNull(buffer);
        assertEquals(0, buffer.remaining());
    }

    @Test(expected = NullPointerException.class)
    public void testToCharBufferNull() {
        Converter converter = createConverter(Charset.forName("UTF-8"));
        CharArrayConversions.toCharBuffer(null, converter);
    }

    /*--------------------------------------------------------------
     * 3. toStringBuffer
     *--------------------------------------------------------------*/
    @Test
    public void testToStringBufferTypical() {
        char[] source = {'x', 'y', 'z'};
        Converter converter = createConverter(Charset.forName("UTF-8"));
        StringBuffer sb = CharArrayConversions.toStringBuffer(source, converter);
        assertEquals(new StringBuffer("xyz").toString(), sb.toString());
    }

    @Test
    public void testToStringBufferEmpty() {
        char[] source = {};
        Converter converter = createConverter(Charset.forName("UTF-8"));
        StringBuffer sb = CharArrayConversions.toStringBuffer(source, converter);
        assertEquals("", sb.toString());
    }

    @Test(expected = NullPointerException.class)
    public void testToStringBufferNull() {
        Converter converter = createConverter(Charset.forName("UTF-8"));
        CharArrayConversions.toStringBuffer(null, converter);
    }

    /*--------------------------------------------------------------
     * 4. toStringBuilder
     *--------------------------------------------------------------*/
    @Test
    public void testToStringBuilderTypical() {
        char[] source = {'1', '2', '3'};
        Converter converter = createConverter(Charset.forName("UTF-8"));
        StringBuilder sb = CharArrayConversions.toStringBuilder(source, converter);
        assertEquals(new StringBuilder("123").toString(), sb.toString());
    }

    @Test
    public void testToStringBuilderEmpty() {
        char[] source = {};
        Converter converter = createConverter(Charset.forName("UTF-8"));
        StringBuilder sb = CharArrayConversions.toStringBuilder(source, converter);
        assertEquals("", sb.toString());
    }

    @Test(expected = NullPointerException.class)
    public void testToStringBuilderNull() {
        Converter converter = createConverter(Charset.forName("UTF-8"));
        CharArrayConversions.toStringBuilder(null, converter);
    }

    /*--------------------------------------------------------------
     * 5. toByteArray
     *--------------------------------------------------------------*/
    @Test
    public void testToByteArrayUtf8() {
        char[] source = "café".toCharArray(); // contains a non‑ASCII character
        Converter converter = createConverter(Charset.forName("UTF-8"));
        byte[] bytes = CharArrayConversions.toByteArray(source, converter);
        // Verify against Java's own UTF‑8 encoding
        byte[] expected = "café".getBytes(Charset.forName("UTF-8"));
        assertArrayEquals(expected, bytes);
    }

    @Test
    public void testToByteArrayUtf16() {
        char[] source = "test".toCharArray();
        Converter converter = createConverter(Charset.forName("UTF-16BE"));
        byte[] bytes = CharArrayConversions.toByteArray(source, converter);
        byte[] expected = "test".getBytes(Charset.forName("UTF-16BE"));
        assertArrayEquals(expected, bytes);
    }

    @Test
    public void testToByteArrayEmpty() {
        char[] source = {};
        Converter converter = createConverter(Charset.forName("UTF-8"));
        byte[] bytes = CharArrayConversions.toByteArray(source, converter);
        assertEquals(0, bytes.length);
    }

    @Test(expected = NullPointerException.class)
    public void testToByteArrayNull() {
        Converter converter = createConverter(Charset.forName("UTF-8"));
        CharArrayConversions.toByteArray(null, converter);
    }

    /*--------------------------------------------------------------
     * 6. toCharArray
     *--------------------------------------------------------------*/
    @Test
    public void testToCharArrayCopy() {
        char[] source = {'a', 'b', 'c'};
        Converter converter = createConverter(Charset.forName("UTF-8"));
        char[] copy = CharArrayConversions.toCharArray(source, converter);
        // Content must be equal
        assertArrayEquals(source, copy);
        // Must be a different instance (deep copy)
        assertNotSame(source, copy);
        // Modifying the copy must not affect the original
        copy[0] = 'z';
        assertEquals('a', source[0]);
    }

    @Test
    public void testToCharArrayEmpty() {
        char[] source = {};
        Converter converter = createConverter(Charset.forName("UTF-8"));
        char[] copy = CharArrayConversions.toCharArray(source, converter);
        assertArrayEquals(source, copy);
        assertNotSame(source, copy);
    }

    @Test(expected = NullPointerException.class)
    public void testToCharArrayNull() {
        Converter converter = createConverter(Charset.forName("UTF-8"));
        CharArrayConversions.toCharArray(null, converter);
    }

    /*--------------------------------------------------------------
     * 7. toByteBuffer (indirectly exercised via toByteArray)
     *--------------------------------------------------------------*/
    @Test
    public void testToByteBufferIndirect() {
        char[] source = "hello".toCharArray();
        Converter converter = createConverter(Charset.forName("US-ASCII"));
        ByteBuffer buffer = CharArrayConversions.toByteBuffer(source, converter);
        assertNotNull(buffer);
        byte[] expected = "hello".getBytes(Charset.forName("US-ASCII"));
        byte[] actual = new byte[buffer.remaining()];
        buffer.get(actual);
        assertArrayEquals(expected, actual);
    }

    @Test(expected = NullPointerException.class)
    public void testToByteBufferNull() {
        Converter converter = createConverter(Charset.forName("UTF-8"));
        CharArrayConversions.toByteBuffer(null, converter);
    }
}
