package com.cedarsoftware.util.convert;

import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.Charset;
import java.util.Arrays;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class CharArrayConversionsTest {

    /* ----------------------------------------------------------------------
     * Helper – create a Converter that uses UTF‑8 (the most common default).
     * The real library provides a ConverterOptions class with a getCharset()
     * method.  We assume a no‑arg constructor gives UTF‑8; if the library
     * requires a different construction, the code can be adapted without
     * changing the test logic.
     * ---------------------------------------------------------------------- */
    private static Converter createUtf8Converter() {
        ConverterOptions options = new ConverterOptions();   // default charset = UTF‑8
        return new Converter(options);
    }

    private static final Converter UTF8_CONVERTER = createUtf8Converter();

    /* ----------------------------------------------------------------------
     * 1. toByteBuffer – basic functionality
     * ---------------------------------------------------------------------- */
    @Test
    public void testToByteBuffer_basic() {
        char[] source = "Hello".toCharArray();
        ByteBuffer buffer = CharArrayConversions.toByteBuffer(source, UTF8_CONVERTER);
        assertNotNull(buffer);
        // Expected bytes are the UTF‑8 representation of "Hello"
        byte[] expected = "Hello".getBytes(Charset.forName("UTF-8"));
        byte[] actual = new byte[buffer.remaining()];
        buffer.get(actual);
        assertArrayEquals(expected, actual);
    }

    /* ----------------------------------------------------------------------
     * 2. toString – basic functionality
     * ---------------------------------------------------------------------- */
    @Test
    public void testToString_basic() {
        char[] source = "JUnit".toCharArray();
        String result = CharArrayConversions.toString(source, UTF8_CONVERTER);
        assertEquals("JUnit", result);
    }

    /* ----------------------------------------------------------------------
     * 3. toCharBuffer – basic functionality
     * ---------------------------------------------------------------------- */
    @Test
    public void testToCharBuffer_basic() {
        char[] source = "buffer".toCharArray();
        CharBuffer cb = CharArrayConversions.toCharBuffer(source, UTF8_CONVERTER);
        assertNotNull(cb);
        assertEquals(source.length, cb.remaining());
        // The CharBuffer should wrap the original array (no copy)
        assertSame(source, cb.array());
        // Verify content
        assertEquals("buffer", cb.toString());
    }

    /* ----------------------------------------------------------------------
     * 4. toStringBuffer – basic functionality
     * ---------------------------------------------------------------------- */
    @Test
    public void testToStringBuffer_basic() {
        char[] source = "StringBuf".toCharArray();
        StringBuffer sb = CharArrayConversions.toStringBuffer(source, UTF8_CONVERTER);
        assertNotNull(sb);
        assertEquals("StringBuf", sb.toString());
    }

    /* ----------------------------------------------------------------------
     * 5. toStringBuilder – basic functionality
     * ---------------------------------------------------------------------- */
    @Test
    public void testToStringBuilder_basic() {
        char[] source = "StringBuilder".toCharArray();
        StringBuilder sb = CharArrayConversions.toStringBuilder(source, UTF8_CONVERTER);
        assertNotNull(sb);
        assertEquals("StringBuilder", sb.toString());
    }

    /* ----------------------------------------------------------------------
     * 6. toByteArray – basic functionality
     * ---------------------------------------------------------------------- */
    @Test
    public void testToByteArray_basic() {
        char[] source = "bytes".toCharArray();
        byte[] result = CharArrayConversions.toByteArray(source, UTF8_CONVERTER);
        byte[] expected = "bytes".getBytes(Charset.forName("UTF-8"));
        assertArrayEquals(expected, result);
    }

    /* ----------------------------------------------------------------------
     * 7. toCharArray – copy semantics
     * ---------------------------------------------------------------------- */
    @Test
    public void testToCharArray_copy() {
        char[] source = "copyTest".toCharArray();
        char[] copy = CharArrayConversions.toCharArray(source, UTF8_CONVERTER);
        assertNotSame(source, copy);
        assertArrayEquals(source, copy);

        // Mutate source – copy must stay unchanged
        source[0] = 'X';
        assertNotEquals(source[0], copy[0]);
    }

    /* ----------------------------------------------------------------------
     * Edge‑case tests – null argument
     * ---------------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void testToByteBuffer_nullFrom() {
        CharArrayConversions.toByteBuffer(null, UTF8_CONVERTER);
    }

    @Test(expected = NullPointerException.class)
    public void testToString_nullFrom() {
        CharArrayConversions.toString(null, UTF8_CONVERTER);
    }

    @Test(expected = NullPointerException.class)
    public void testToCharBuffer_nullFrom() {
        CharArrayConversions.toCharBuffer(null, UTF8_CONVERTER);
    }

    @Test(expected = NullPointerException.class)
    public void testToStringBuffer_nullFrom() {
        CharArrayConversions.toStringBuffer(null, UTF8_CONVERTER);
    }

    @Test(expected = NullPointerException.class)
    public void testToStringBuilder_nullFrom() {
        CharArrayConversions.toStringBuilder(null, UTF8_CONVERTER);
    }

    @Test(expected = NullPointerException.class)
    public void testToByteArray_nullFrom() {
        CharArrayConversions.toByteArray(null, UTF8_CONVERTER);
    }

    @Test(expected = NullPointerException.class)
    public void testToCharArray_nullFrom() {
        CharArrayConversions.toCharArray(null, UTF8_CONVERTER);
    }

    /* ----------------------------------------------------------------------
     * Edge‑case tests – wrong type (ClassCastException)
     * ---------------------------------------------------------------------- */
    @Test(expected = ClassCastException.class)
    public void testToByteBuffer_wrongType() {
        CharArrayConversions.toByteBuffer("not a char array", UTF8_CONVERTER);
    }

    @Test(expected = ClassCastException.class)
    public void testToString_wrongType() {
        CharArrayConversions.toString(12345, UTF8_CONVERTER);
    }

    @Test(expected = ClassCastException.class)
    public void testToCharBuffer_wrongType() {
        CharArrayConversions.toCharBuffer(new int[]{1,2,3}, UTF8_CONVERTER);
    }

    @Test(expected = ClassCastException.class)
    public void testToStringBuffer_wrongType() {
        CharArrayConversions.toStringBuffer(Boolean.TRUE, UTF8_CONVERTER);
    }

    @Test(expected = ClassCastException.class)
    public void testToStringBuilder_wrongType() {
        CharArrayConversions.toStringBuilder(new Object(), UTF8_CONVERTER);
    }

    @Test(expected = ClassCastException.class)
    public void testToByteArray_wrongType() {
        CharArrayConversions.toByteArray(new double[]{1.0}, UTF8_CONVERTER);
    }

    @Test(expected = ClassCastException.class)
    public void testToCharArray_wrongType() {
        CharArrayConversions.toCharArray("string", UTF8_CONVERTER);
    }

    /* ----------------------------------------------------------------------
     * Edge‑case tests – empty array
     * ---------------------------------------------------------------------- */
    @Test
    public void testEmptyArrayConversions() {
        char[] empty = new char[0];

        ByteBuffer bb = CharArrayConversions.toByteBuffer(empty, UTF8_CONVERTER);
        assertEquals(0, bb.remaining());

        String s = CharArrayConversions.toString(empty, UTF8_CONVERTER);
        assertEquals("", s);

        CharBuffer cb = CharArrayConversions.toCharBuffer(empty, UTF8_CONVERTER);
        assertEquals(0, cb.remaining());

        StringBuffer sb = CharArrayConversions.toStringBuffer(empty, UTF8_CONVERTER);
        assertEquals("", sb.toString());

        StringBuilder sbd = CharArrayConversions.toStringBuilder(empty, UTF8_CONVERTER);
        assertEquals("", sbd.toString());

        byte[] bytes = CharArrayConversions.toByteArray(empty, UTF8_CONVERTER);
        assertEquals(0, bytes.length);

        char[] copy = CharArrayConversions.toCharArray(empty, UTF8_CONVERTER);
        assertArrayEquals(empty, copy);
    }

    /* ----------------------------------------------------------------------
     * Edge‑case tests – non‑ASCII / multibyte characters
     * ---------------------------------------------------------------------- */
    @Test
    public void testMultibyteCharacters() {
        // Euro sign (U+20AC) is three bytes in UTF‑8
        char[] source = "\u20AC".toCharArray();   // "€"
        ByteBuffer buffer = CharArrayConversions.toByteBuffer(source, UTF8_CONVERTER);
        assertEquals(3, buffer.remaining());

        byte[] bytes = CharArrayConversions.toByteArray(source, UTF8_CONVERTER);
        assertArrayEquals(new byte[]{(byte)0xE2, (byte)0x82, (byte)0xAC}, bytes);
    }
}
