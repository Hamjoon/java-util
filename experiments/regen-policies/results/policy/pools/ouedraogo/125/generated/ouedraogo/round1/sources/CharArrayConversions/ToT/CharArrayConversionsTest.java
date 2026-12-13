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

    /** Helper to create a Converter that uses UTF‑8 charset. */
    private static Converter utf8Converter() {
        // ConverterOptions is assumed to have a default constructor and a
        // setter/getter for the charset. If the real API differs, adjust accordingly.
        ConverterOptions options = new ConverterOptions();
        // The real class likely has a method like setCharset(Charset).  If not,
        // the default charset will be used (which is UTF‑8 on most platforms).
        // Here we use reflection only as a last resort to keep the test self‑contained.
        try {
            options.getClass()
                    .getMethod("setCharset", Charset.class)
                    .invoke(options, Charset.forName("UTF-8"));
        } catch (Exception ignored) {
            // If the method does not exist, rely on the default charset.
        }
        return new Converter(options);
    }

    /* -------------------- toString -------------------- */

    @Test
    public void testToStringWithNormalChars() {
        char[] source = {'J', 'u', 'n', 'i', 't'};
        String result = CharArrayConversions.toString(source, utf8Converter());
        assertEquals("JUnit", result);
    }

    @Test
    public void testToStringWithEmptyArray() {
        char[] source = new char[0];
        String result = CharArrayConversions.toString(source, utf8Converter());
        assertEquals("", result);
    }

    @Test(expected = ClassCastException.class)
    public void testToStringWithInvalidType() {
        // Passing a non‑char[] should cause a ClassCastException inside the method.
        CharArrayConversions.toString("not a char array", utf8Converter());
    }

    /* -------------------- toCharBuffer -------------------- */

    @Test
    public void testToCharBufferContent() {
        char[] source = {'a', 'b', 'c'};
        CharBuffer buffer = CharArrayConversions.toCharBuffer(source, utf8Converter());
        assertEquals(3, buffer.remaining());
        assertEquals('a', buffer.get());
        assertEquals('b', buffer.get());
        assertEquals('c', buffer.get());
    }

    @Test
    public void testToCharBufferIsBackedByOriginalArray() {
        char[] source = {'x', 'y'};
        CharBuffer buffer = CharArrayConversions.toCharBuffer(source, utf8Converter());
        // modify the original array
        source[0] = 'z';
        buffer.rewind(); // reset position
        assertEquals('z', buffer.get());
    }

    @Test(expected = ClassCastException.class)
    public void testToCharBufferWithInvalidObject() {
        CharArrayConversions.toCharBuffer(12345, utf8Converter());
    }

    /* -------------------- toStringBuffer -------------------- */

    @Test
    public void testToStringBufferMatchesContent() {
        char[] source = {'h', 'e', 'l', 'l', 'o'};
        StringBuffer sb = CharArrayConversions.toStringBuffer(source, utf8Converter());
        assertEquals("hello", sb.toString());
    }

    @Test
    public void testToStringBufferEmpty() {
        char[] source = new char[0];
        StringBuffer sb = CharArrayConversions.toStringBuffer(source, utf8Converter());
        assertEquals(0, sb.length());
    }

    /* -------------------- toStringBuilder -------------------- */

    @Test
    public void testToStringBuilderMatchesContent() {
        char[] source = {'J', 'a', 'v', 'a'};
        StringBuilder sb = CharArrayConversions.toStringBuilder(source, utf8Converter());
        assertEquals("Java", sb.toString());
    }

    @Test
    public void testToStringBuilderEmpty() {
        char[] source = new char[0];
        StringBuilder sb = CharArrayConversions.toStringBuilder(source, utf8Converter());
        assertEquals(0, sb.length());
    }

    /* -------------------- toByteBuffer -------------------- */

    @Test
    public void testToByteBufferUtf8Encoding() {
        // Using characters that have a multi‑byte representation in UTF‑8
        char[] source = {'é', 'Ω', '字'};
        ByteBuffer buffer = CharArrayConversions.toByteBuffer(source, utf8Converter());

        // Expected bytes calculated via standard UTF‑8 encoding
        byte[] expected = new String(source).getBytes(Charset.forName("UTF-8"));
        byte[] actual = new byte[buffer.remaining()];
        buffer.get(actual);
        assertArrayEquals(expected, actual);
    }

    @Test
    public void testToByteBufferEmpty() {
        char[] source = new char[0];
        ByteBuffer buffer = CharArrayConversions.toByteBuffer(source, utf8Converter());
        assertEquals(0, buffer.remaining());
    }

    /* -------------------- toByteArray -------------------- */

    @Test
    public void testToByteArrayMatchesByteBuffer() {
        char[] source = {'a', 'b', 'c'};
        byte[] expected = new String(source).getBytes(Charset.forName("UTF-8"));
        byte[] actual = CharArrayConversions.toByteArray(source, utf8Converter());
        assertArrayEquals(expected, actual);
    }

    @Test
    public void testToByteArrayEmpty() {
        char[] source = new char[0];
        byte[] actual = CharArrayConversions.toByteArray(source, utf8Converter());
        assertEquals(0, actual.length);
    }

    /* -------------------- toCharArray -------------------- */

    @Test
    public void testToCharArrayCreatesCopy() {
        char[] source = {'x', 'y', 'z'};
        char[] copy = CharArrayConversions.toCharArray(source, utf8Converter());

        // Content must be equal
        assertArrayEquals(source, copy);
        // But they must be different objects (deep copy)
        assertNotSame(source, copy);

        // Mutating the original must not affect the copy
        source[0] = 'a';
        assertEquals('x', copy[0]);
    }

    @Test
    public void testToCharArrayEmpty() {
        char[] source = new char[0];
        char[] copy = CharArrayConversions.toCharArray(source, utf8Converter());
        assertEquals(0, copy.length);
        assertNotSame(source, copy);
    }

    @Test(expected = ClassCastException.class)
    public void testToCharArrayWithInvalidObject() {
        CharArrayConversions.toCharArray("string", utf8Converter());
    }
}
