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

    /* -----------------------------------------------------------------------
     * Helper – creates a Converter that uses UTF‑8 charset (the most common case)
     * ----------------------------------------------------------------------- */
    private static Converter utf8Converter() {
        // The real library provides a constructor Converter(ConverterOptions)
        // and ConverterOptions has a constructor that accepts a Charset.
        // We rely on those public signatures.
        ConverterOptions options = new ConverterOptions(StandardCharsets.UTF_8);
        return new Converter(options);
    }

    /* -----------------------------------------------------------------------
     * 1.  toString
     * ----------------------------------------------------------------------- */
    @Test
    public void testToStringTypical() {
        char[] src = {'h', 'e', 'l', 'l', 'o'};
        String result = CharArrayConversions.toString(src, null);
        assertEquals("hello", result);
    }

    @Test
    public void testToStringEmpty() {
        char[] src = {};
        String result = CharArrayConversions.toString(src, null);
        assertEquals("", result);
    }

    @Test(expected = NullPointerException.class)
    public void testToStringNull() {
        CharArrayConversions.toString(null, null);
    }

    /* -----------------------------------------------------------------------
     * 2.  toCharBuffer
     * ----------------------------------------------------------------------- */
    @Test
    public void testToCharBufferTypical() {
        char[] src = {'a', 'b', 'c'};
        CharBuffer buffer = CharArrayConversions.toCharBuffer(src, null);
        assertEquals(3, buffer.remaining());
        assertEquals('a', buffer.get());
        assertEquals('b', buffer.get());
        assertEquals('c', buffer.get());
    }

    @Test
    public void testToCharBufferEmpty() {
        char[] src = {};
        CharBuffer buffer = CharArrayConversions.toCharBuffer(src, null);
        assertEquals(0, buffer.remaining());
    }

    @Test(expected = NullPointerException.class)
    public void testToCharBufferNull() {
        CharArrayConversions.toCharBuffer(null, null);
    }

    /* -----------------------------------------------------------------------
     * 3.  toStringBuffer
     * ----------------------------------------------------------------------- */
    @Test
    public void testToStringBufferTypical() {
        char[] src = {'J', 'U', 'N', 'I', 'T'};
        StringBuffer sb = CharArrayConversions.toStringBuffer(src, null);
        assertEquals("JUNIT", sb.toString());
    }

    @Test
    public void testToStringBufferEmpty() {
        char[] src = {};
        StringBuffer sb = CharArrayConversions.toStringBuffer(src, null);
        assertEquals("", sb.toString());
    }

    @Test(expected = NullPointerException.class)
    public void testToStringBufferNull() {
        CharArrayConversions.toStringBuffer(null, null);
    }

    /* -----------------------------------------------------------------------
     * 4.  toStringBuilder
     * ----------------------------------------------------------------------- */
    @Test
    public void testToStringBuilderTypical() {
        char[] src = {'T', 'e', 's', 't'};
        StringBuilder sb = CharArrayConversions.toStringBuilder(src, null);
        assertEquals("Test", sb.toString());
    }

    @Test
    public void testToStringBuilderEmpty() {
        char[] src = {};
        StringBuilder sb = CharArrayConversions.toStringBuilder(src, null);
        assertEquals("", sb.toString());
    }

    @Test(expected = NullPointerException.class)
    public void testToStringBuilderNull() {
        CharArrayConversions.toStringBuilder(null, null);
    }

    /* -----------------------------------------------------------------------
     * 5.  toByteArray
     * ----------------------------------------------------------------------- */
    @Test
    public void testToByteArrayTypical() {
        char[] src = {'A', 'B', 'C'};
        Converter conv = utf8Converter();
        byte[] bytes = CharArrayConversions.toByteArray(src, conv);
        // UTF‑8 for "ABC" is 0x41 0x42 0x43
        assertArrayEquals(new byte[]{0x41, 0x42, 0x43}, bytes);
    }

    @Test
    public void testToByteArrayUnicode() {
        // Musical Symbol G Clef U+1D11E → surrogate pair \uD834\uDD1E
        char[] src = "𝄞".toCharArray();
        Converter conv = utf8Converter();
        byte[] bytes = CharArrayConversions.toByteArray(src, conv);
        // UTF‑8 encoding of U+1D11E is 0xF0 0x9D 0x84 0x9E
        assertArrayEquals(new byte[]{(byte)0xF0, (byte)0x9D, (byte)0x84, (byte)0x9E}, bytes);
    }

    @Test
    public void testToByteArrayEmpty() {
        char[] src = {};
        Converter conv = utf8Converter();
        byte[] bytes = CharArrayConversions.toByteArray(src, conv);
        assertEquals(0, bytes.length);
    }

    @Test(expected = NullPointerException.class)
    public void testToByteArrayNullSource() {
        Converter conv = utf8Converter();
        CharArrayConversions.toByteArray(null, conv);
    }

    @Test(expected = NullPointerException.class)
    public void testToByteArrayNullConverter() {
        char[] src = {'x'};
        CharArrayConversions.toByteArray(src, null);
    }

    /* -----------------------------------------------------------------------
     * 6.  toByteBuffer
     * ----------------------------------------------------------------------- */
    @Test
    public void testToByteBufferTypical() {
        char[] src = {'x', 'y', 'z'};
        Converter conv = utf8Converter();
        ByteBuffer buffer = CharArrayConversions.toByteBuffer(src, conv);
        byte[] expected = new byte[]{0x78, 0x79, 0x7A}; // 'x','y','z' in UTF‑8
        assertEquals(expected.length, buffer.remaining());
        byte[] actual = new byte[buffer.remaining()];
        buffer.get(actual);
        assertArrayEquals(expected, actual);
    }

    @Test
    public void testToByteBufferUnicode() {
        char[] src = "𝄞".toCharArray(); // surrogate pair
        Converter conv = utf8Converter();
        ByteBuffer buffer = CharArrayConversions.toByteBuffer(src, conv);
        byte[] expected = new byte[]{(byte)0xF0, (byte)0x9D, (byte)0x84, (byte)0x9E};
        assertEquals(expected.length, buffer.remaining());
        byte[] actual = new byte[buffer.remaining()];
        buffer.get(actual);
        assertArrayEquals(expected, actual);
    }

    @Test
    public void testToByteBufferEmpty() {
        char[] src = {};
        Converter conv = utf8Converter();
        ByteBuffer buffer = CharArrayConversions.toByteBuffer(src, conv);
        assertEquals(0, buffer.remaining());
    }

    @Test(expected = NullPointerException.class)
    public void testToByteBufferNullSource() {
        Converter conv = utf8Converter();
        CharArrayConversions.toByteBuffer(null, conv);
    }

    @Test(expected = NullPointerException.class)
    public void testToByteBufferNullConverter() {
        char[] src = {'a'};
        CharArrayConversions.toByteBuffer(src, null);
    }

    /* -----------------------------------------------------------------------
     * 7.  toCharArray
     * ----------------------------------------------------------------------- */
    @Test
    public void testToCharArrayCopy() {
        char[] src = {'p', 'q', 'r'};
        char[] copy = CharArrayConversions.toCharArray(src, null);
        assertArrayEquals(src, copy);
        // Verify that it is a defensive copy
        src[0] = 'z';
        assertNotEquals(src[0], copy[0]);
    }

    @Test
    public void testToCharArrayEmpty() {
        char[] src = {};
        char[] copy = CharArrayConversions.toCharArray(src, null);
        assertArrayEquals(src, copy);
        assertEquals(0, copy.length);
    }

    @Test(expected = NullPointerException.class)
    public void testToCharArrayNull() {
        CharArrayConversions.toCharArray(null, null);
    }
}
