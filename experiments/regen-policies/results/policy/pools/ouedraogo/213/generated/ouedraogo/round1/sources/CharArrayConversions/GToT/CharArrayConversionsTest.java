package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharArrayConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;

import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.Charset;
import java.util.Arrays;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class CharArrayConversionsTest {

    /** Helper that creates a default Converter (uses default Charset, typically UTF‑8). */
    private static Converter defaultConverter() {
        return new Converter(new ConverterOptions());
    }

    /* -------------------------------------------------
       1.  toString – normal, empty, null, wrong type
       ------------------------------------------------- */

    @Test
    public void testToString_normal() {
        char[] src = {'h', 'e', 'l', 'l', 'o'};
        String result = CharArrayConversions.toString(src, defaultConverter());
        assertEquals("hello", result);
    }

    @Test
    public void testToString_empty() {
        char[] src = new char[0];
        String result = CharArrayConversions.toString(src, defaultConverter());
        assertEquals("", result);
    }

    @Test(expected = NullPointerException.class)
    public void testToString_null() {
        CharArrayConversions.toString(null, defaultConverter());
    }

    @Test(expected = ClassCastException.class)
    public void testToString_wrongType() {
        // Passing a String instead of a char[]
        CharArrayConversions.toString("not a char array", defaultConverter());
    }

    /* -------------------------------------------------
       2.  toCharBuffer – normal, empty, null, wrong type
       ------------------------------------------------- */

    @Test
    public void testToCharBuffer_normal() {
        char[] src = {'J', 'U', 'N', 'I', 'T'};
        CharBuffer buffer = CharArrayConversions.toCharBuffer(src, defaultConverter());
        assertNotNull(buffer);
        assertEquals(src.length, buffer.remaining());
        assertEquals("JUNIT", buffer.toString());
    }

    @Test
    public void testToCharBuffer_empty() {
        char[] src = new char[0];
        CharBuffer buffer = CharArrayConversions.toCharBuffer(src, defaultConverter());
        assertNotNull(buffer);
        assertEquals(0, buffer.remaining());
        assertEquals("", buffer.toString());
    }

    @Test(expected = NullPointerException.class)
    public void testToCharBuffer_null() {
        CharArrayConversions.toCharBuffer(null, defaultConverter());
    }

    @Test(expected = ClassCastException.class)
    public void testToCharBuffer_wrongType() {
        CharArrayConversions.toCharBuffer("abc", defaultConverter());
    }

    /* -------------------------------------------------
       3.  toStringBuffer – normal, empty
       ------------------------------------------------- */

    @Test
    public void testToStringBuffer_normal() {
        char[] src = {'A', 'B', 'C'};
        StringBuffer sb = CharArrayConversions.toStringBuffer(src, defaultConverter());
        assertEquals("ABC", sb.toString());
    }

    @Test
    public void testToStringBuffer_empty() {
        char[] src = new char[0];
        StringBuffer sb = CharArrayConversions.toStringBuffer(src, defaultConverter());
        assertEquals("", sb.toString());
    }

    /* -------------------------------------------------
       4.  toStringBuilder – normal, empty
       ------------------------------------------------- */

    @Test
    public void testToStringBuilder_normal() {
        char[] src = {'x', 'y', 'z'};
        StringBuilder sb = CharArrayConversions.toStringBuilder(src, defaultConverter());
        assertEquals("xyz", sb.toString());
    }

    @Test
    public void testToStringBuilder_empty() {
        char[] src = new char[0];
        StringBuilder sb = CharArrayConversions.toStringBuilder(src, defaultConverter());
        assertEquals("", sb.toString());
    }

    /* -------------------------------------------------
       5.  toByteArray – normal, empty, Unicode, null, wrong type
       ------------------------------------------------- */

    @Test
    public void testToByteArray_ascii() {
        char[] src = {'a', 'b', 'c'};
        byte[] bytes = CharArrayConversions.toByteArray(src, defaultConverter());
        // Default charset is UTF‑8, ASCII chars encode to one byte each
        assertArrayEquals(new byte[] { 'a', 'b', 'c' }, bytes);
    }

    @Test
    public void testToByteArray_unicode() {
        // Ω (U+03A9) and 漢 (U+6F22) each take 2 and 3 bytes in UTF‑8 respectively
        char[] src = {'Ω', '漢'};
        byte[] bytes = CharArrayConversions.toByteArray(src, defaultConverter());

        byte[] expected = "Ω漢".getBytes(Charset.forName("UTF-8"));
        assertArrayEquals(expected, bytes);
    }

    @Test
    public void testToByteArray_empty() {
        char[] src = new char[0];
        byte[] bytes = CharArrayConversions.toByteArray(src, defaultConverter());
        assertEquals(0, bytes.length);
    }

    @Test(expected = NullPointerException.class)
    public void testToByteArray_null() {
        CharArrayConversions.toByteArray(null, defaultConverter());
    }

    @Test(expected = ClassCastException.class)
    public void testToByteArray_wrongType() {
        CharArrayConversions.toByteArray("not a char[]", defaultConverter());
    }

    /* -------------------------------------------------
       6.  toByteBuffer – normal, empty, Unicode, null, wrong type
       ------------------------------------------------- */

    @Test
    public void testToByteBuffer_ascii() {
        char[] src = {'1', '2', '3'};
        ByteBuffer buffer = CharArrayConversions.toByteBuffer(src, defaultConverter());
        byte[] actual = new byte[buffer.remaining()];
        buffer.get(actual);
        assertArrayEquals(new byte[] { '1', '2', '3' }, actual);
    }

    @Test
    public void testToByteBuffer_unicode() {
        char[] src = {'Ω', '漢'};
        ByteBuffer buffer = CharArrayConversions.toByteBuffer(src, defaultConverter());
        byte[] actual = new byte[buffer.remaining()];
        buffer.get(actual);
        byte[] expected = "Ω漢".getBytes(Charset.forName("UTF-8"));
        assertArrayEquals(expected, actual);
    }

    @Test
    public void testToByteBuffer_empty() {
        char[] src = new char[0];
        ByteBuffer buffer = CharArrayConversions.toByteBuffer(src, defaultConverter());
        assertEquals(0, buffer.remaining());
    }

    @Test(expected = NullPointerException.class)
    public void testToByteBuffer_null() {
        CharArrayConversions.toByteBuffer(null, defaultConverter());
    }

    @Test(expected = ClassCastException.class)
    public void testToByteBuffer_wrongType() {
        CharArrayConversions.toByteBuffer("oops", defaultConverter());
    }

    /* -------------------------------------------------
       7.  toCharArray – copy semantics, empty, null, wrong type
       ------------------------------------------------- */

    @Test
    public void testToCharArray_copy() {
        char[] original = {'p', 'q', 'r'};
        char[] copy = CharArrayConversions.toCharArray(original, defaultConverter());
        assertArrayEquals(original, copy);
        // Mutate original – copy must stay unchanged
        original[0] = 'z';
        assertNotEquals(original[0], copy[0]);
        assertEquals('p', copy[0]);
    }

    @Test
    public void testToCharArray_empty() {
        char[] original = new char[0];
        char[] copy = CharArrayConversions.toCharArray(original, defaultConverter());
        assertArrayEquals(original, copy);
        assertNotSame(original, copy); // should be a new array
    }

    @Test(expected = NullPointerException.class)
    public void testToCharArray_null() {
        CharArrayConversions.toCharArray(null, defaultConverter());
    }

    @Test(expected = ClassCastException.class)
    public void testToCharArray_wrongType() {
        CharArrayConversions.toCharArray("not a char[]", defaultConverter());
    }

    /* -------------------------------------------------
       8.  Large array handling (stress test)
       ------------------------------------------------- */

    @Test
    public void testLargeArrayConversions() {
        int size = 10_000;
        char[] large = new char[size];
        Arrays.fill(large, 'x');

        // toString
        String s = CharArrayConversions.toString(large, defaultConverter());
        assertEquals(size, s.length());
        assertThat(s, everyItem(is('x')));

        // toCharArray copy
        char[] copy = CharArrayConversions.toCharArray(large, defaultConverter());
        assertArrayEquals(large, copy);
        // modify source – copy unaffected
        large[0] = 'y';
        assertEquals('x', copy[0]);

        // toByteArray (UTF‑8, each 'x' is 1 byte)
        byte[] bytes = CharArrayConversions.toByteArray(large, defaultConverter());
        assertEquals(size, bytes.length);
        for (byte b : bytes) {
            assertEquals((byte) 'x', b);
        }
    }
}
