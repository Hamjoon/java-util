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

    /** Helper that creates a Converter using the default options (UTF‑8). */
    private static Converter createDefaultConverter() {
        // The library provides a public constructor Converter(ConverterOptions)
        // and a public no‑arg constructor for ConverterOptions that defaults to UTF‑8.
        return new Converter(new ConverterOptions());
    }

    /* -------------------------------------------------
     * Basic happy‑path tests
     * ------------------------------------------------- */

    @Test
    public void testToString_basic() {
        Converter conv = createDefaultConverter();
        char[] src = {'h', 'e', 'l', 'l', 'o'};
        String result = CharArrayConversions.toString(src, conv);
        assertEquals("hello", result);
    }

    @Test
    public void testToCharBuffer_basic() {
        Converter conv = createDefaultConverter();
        char[] src = {'J', 'U', 'N', 'I', 'T'};
        CharBuffer buf = CharArrayConversions.toCharBuffer(src, conv);
        assertEquals(CharBuffer.wrap(src), buf);
    }

    @Test
    public void testToStringBuffer_basic() {
        Converter conv = createDefaultConverter();
        char[] src = {'A', 'B', 'C'};
        StringBuffer sb = CharArrayConversions.toStringBuffer(src, conv);
        assertEquals("ABC", sb.toString());
    }

    @Test
    public void testToStringBuilder_basic() {
        Converter conv = createDefaultConverter();
        char[] src = {'x', 'y', 'z'};
        StringBuilder sb = CharArrayConversions.toStringBuilder(src, conv);
        assertEquals("xyz", sb.toString());
    }

    @Test
    public void testToByteBuffer_basic() {
        Converter conv = createDefaultConverter();
        char[] src = {'J', 'a', 'v', 'a'};
        ByteBuffer buffer = CharArrayConversions.toByteBuffer(src, conv);
        Charset cs = conv.getOptions().getCharset();   // expected UTF‑8
        ByteBuffer expected = cs.encode(CharBuffer.wrap(src));
        assertArrayEquals(expected.array(), buffer.array());
    }

    @Test
    public void testToByteArray_basic() {
        Converter conv = createDefaultConverter();
        char[] src = {'1', '2', '3'};
        byte[] bytes = CharArrayConversions.toByteArray(src, conv);
        Charset cs = conv.getOptions().getCharset();
        assertArrayEquals("123".getBytes(cs), bytes);
    }

    @Test
    public void testToCharArray_copyIsIndependent() {
        Converter conv = createDefaultConverter();
        char[] original = {'a', 'b', 'c'};
        char[] copy = CharArrayConversions.toCharArray(original, conv);
        assertArrayEquals(original, copy);
        // mutate original – copy must stay unchanged
        original[0] = 'z';
        assertEquals('a', copy[0]);
    }

    /* -------------------------------------------------
     * Edge‑case tests
     * ------------------------------------------------- */

    @Test
    public void testEmptyArrayConversions() {
        Converter conv = createDefaultConverter();
        char[] empty = new char[0];

        assertEquals("", CharArrayConversions.toString(empty, conv));
        assertEquals(CharBuffer.wrap(empty), CharArrayConversions.toCharBuffer(empty, conv));
        assertEquals("", CharArrayConversions.toStringBuffer(empty, conv).toString());
        assertEquals("", CharArrayConversions.toStringBuilder(empty, conv).toString());
        assertEquals(0, CharArrayConversions.toByteArray(empty, conv).length);
        assertEquals(0, CharArrayConversions.toCharArray(empty, conv).length);
        assertEquals(0, CharArrayConversions.toByteBuffer(empty, conv).remaining());
    }

    @Test(expected = NullPointerException.class)
    public void testToString_nullInput() {
        Converter conv = createDefaultConverter();
        CharArrayConversions.toString(null, conv);
    }

    @Test(expected = NullPointerException.class)
    public void testToCharBuffer_nullInput() {
        Converter conv = createDefaultConverter();
        CharArrayConversions.toCharBuffer(null, conv);
    }

    @Test(expected = NullPointerException.class)
    public void testToStringBuffer_nullInput() {
        Converter conv = createDefaultConverter();
        CharArrayConversions.toStringBuffer(null, conv);
    }

    @Test(expected = NullPointerException.class)
    public void testToStringBuilder_nullInput() {
        Converter conv = createDefaultConverter();
        CharArrayConversions.toStringBuilder(null, conv);
    }

    @Test(expected = NullPointerException.class)
    public void testToByteBuffer_nullInput() {
        Converter conv = createDefaultConverter();
        CharArrayConversions.toByteBuffer(null, conv);
    }

    @Test(expected = NullPointerException.class)
    public void testToByteArray_nullInput() {
        Converter conv = createDefaultConverter();
        CharArrayConversions.toByteArray(null, conv);
    }

    @Test(expected = NullPointerException.class)
    public void testToCharArray_nullInput() {
        Converter conv = createDefaultConverter();
        CharArrayConversions.toCharArray(null, conv);
    }

    @Test
    public void testLargeArrayConversion() {
        Converter conv = createDefaultConverter();
        int size = 10_000;
        char[] large = new char[size];
        Arrays.setAll(large, i -> (char) ('a' + (i % 26)));

        // Verify that the whole content survives the round‑trip to byte array
        byte[] bytes = CharArrayConversions.toByteArray(large, conv);
        Charset cs = conv.getOptions().getCharset();
        assertArrayEquals(new String(large).getBytes(cs), bytes);
    }

    @Test
    public void testSurrogatePairEncoding() {
        Converter conv = createDefaultConverter();
        // Unicode character U+1F600 (GRINNING FACE) – represented by a surrogate pair in UTF‑16
        char[] smile = Character.toChars(0x1F600);
        byte[] bytes = CharArrayConversions.toByteArray(smile, conv);
        Charset cs = conv.getOptions().getCharset();
        assertArrayEquals(new String(smile).getBytes(cs), bytes);
    }
}
