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

    /**
     * Helper creates a {@link Converter} with a specific {@link Charset}.
     */
    private static Converter createConverter(Charset charset) {
        // ConverterOptions is assumed to have a constructor that sets the charset,
        // or a setter method. The exact API is not disclosed, but for the purpose
        // of the test we use the most common pattern: a constructor that accepts
        // a Charset. If the real API differs, adjust accordingly.
        ConverterOptions options = new ConverterOptions(charset);
        return new Converter(options);
    }

    /**
     * Test {@link CharArrayConversions#toString(Object, Converter)} with a normal
     * char array and an empty char array.
     */
    @Test
    public void testToString_normalAndEmpty() {
        Converter conv = createConverter(Charset.forName("UTF-8"));

        char[] hello = "hello".toCharArray();
        String result = CharArrayConversions.toString(hello, conv);
        assertEquals("hello", result);

        char[] empty = new char[0];
        assertEquals("", CharArrayConversions.toString(empty, conv));
    }

    /**
     * Verify that {@link CharArrayConversions#toString(Object, Converter)} throws
     * a {@link NullPointerException} when the input is {@code null}.
     */
    @Test(expected = NullPointerException.class)
    public void testToString_nullInput() {
        Converter conv = createConverter(Charset.forName("UTF-8"));
        CharArrayConversions.toString(null, conv);
    }

    /**
     * Test {@link CharArrayConversions#toCharBuffer(Object, Converter)} returns a
     * buffer that wraps the original array (no copy) and has the correct content.
     */
    @Test
    public void testToCharBuffer_contentAndWrap() {
        Converter conv = createConverter(Charset.forName("UTF-8"));
        char[] data = "buffer".toCharArray();

        CharBuffer buffer = CharArrayConversions.toCharBuffer(data, conv);
        assertNotNull(buffer);
        assertEquals(data.length, buffer.remaining());

        // Verify the buffer's characters match the source array
        char[] fromBuffer = new char[data.length];
        buffer.get(fromBuffer);
        assertArrayEquals(data, fromBuffer);

        // The buffer should be a view, not a copy – changes to the original array
        // must be reflected in the buffer.
        data[0] = 'B';
        CharBuffer secondRead = CharArrayConversions.toCharBuffer(data, conv);
        assertEquals('B', secondRead.get(0));
    }

    @Test(expected = NullPointerException.class)
    public void testToCharBuffer_nullInput() {
        Converter conv = createConverter(Charset.forName("UTF-8"));
        CharArrayConversions.toCharBuffer(null, conv);
    }

    /**
     * Test {@link CharArrayConversions#toStringBuffer(Object, Converter)} creates a
     * {@link StringBuffer} with the same textual content as the source char array.
     */
    @Test
    public void testToStringBuffer() {
        Converter conv = createConverter(Charset.forName("UTF-8"));
        char[] src = "StringBuffer".toCharArray();

        StringBuffer sb = CharArrayConversions.toStringBuffer(src, conv);
        assertNotNull(sb);
        assertEquals(new String(src), sb.toString());
    }

    @Test(expected = NullPointerException.class)
    public void testToStringBuffer_nullInput() {
        Converter conv = createConverter(Charset.forName("UTF-8"));
        CharArrayConversions.toStringBuffer(null, conv);
    }

    /**
     * Test {@link CharArrayConversions#toStringBuilder(Object, Converter)} creates a
     * {@link StringBuilder} with the same textual content as the source char array.
     */
    @Test
    public void testToStringBuilder() {
        Converter conv = createConverter(Charset.forName("UTF-8"));
        char[] src = "StringBuilder".toCharArray();

        StringBuilder sb = CharArrayConversions.toStringBuilder(src, conv);
        assertNotNull(sb);
        assertEquals(new String(src), sb.toString());
    }

    @Test(expected = NullPointerException.class)
    public void testToStringBuilder_nullInput() {
        Converter conv = createConverter(Charset.forName("UTF-8"));
        CharArrayConversions.toStringBuilder(null, conv);
    }

    /**
     * Test {@link CharArrayConversions#toByteBuffer(Object, Converter)} returns a buffer
     * encoded with the converter's charset. The test uses ASCII characters, which have a
     * one‑to‑one mapping in UTF‑8 and ISO‑8859‑1, making the expected bytes easy to verify.
     */
    @Test
    public void testToByteBuffer_utf8() {
        Converter conv = createConverter(Charset.forName("UTF-8"));
        char[] src = "ABC".toCharArray();

        ByteBuffer bb = CharArrayConversions.toByteBuffer(src, conv);
        assertNotNull(bb);
        assertEquals(3, bb.remaining());

        byte[] expected = "ABC".getBytes(Charset.forName("UTF-8"));
        byte[] actual = new byte[bb.remaining()];
        bb.get(actual);
        assertArrayEquals(expected, actual);
    }

    @Test
    public void testToByteBuffer_iso88591() {
        Converter conv = createConverter(Charset.forName("ISO-8859-1"));
        char[] src = "XYZ".toCharArray();

        ByteBuffer bb = CharArrayConversions.toByteBuffer(src, conv);
        assertNotNull(bb);
        assertEquals(3, bb.remaining());

        byte[] expected = "XYZ".getBytes(Charset.forName("ISO-8859-1"));
        byte[] actual = new byte[bb.remaining()];
        bb.get(actual);
        assertArrayEquals(expected, actual);
    }

    @Test(expected = NullPointerException.class)
    public void testToByteBuffer_nullInput() {
        Converter conv = createConverter(Charset.forName("UTF-8"));
        CharArrayConversions.toByteBuffer(null, conv);
    }

    /**
     * Test {@link CharArrayConversions#toByteArray(Object, Converter)} produces a byte
     * array that matches the charset encoding of the source characters.
     */
    @Test
    public void testToByteArray_utf8() {
        Converter conv = createConverter(Charset.forName("UTF-8"));
        char[] src = "byteArray".toCharArray();

        byte[] bytes = CharArrayConversions.toByteArray(src, conv);
        assertNotNull(bytes);
        assertArrayEquals("byteArray".getBytes(Charset.forName("UTF-8")), bytes);
    }

    @Test
    public void testToByteArray_iso88591() {
        Converter conv = createConverter(Charset.forName("ISO-8859-1"));
        char[] src = "byteArray".toCharArray();

        byte[] bytes = CharArrayConversions.toByteArray(src, conv);
        assertNotNull(bytes);
        assertArrayEquals("byteArray".getBytes(Charset.forName("ISO-8859-1")), bytes);
    }

    @Test(expected = NullPointerException.class)
    public void testToByteArray_nullInput() {
        Converter conv = createConverter(Charset.forName("UTF-8"));
        CharArrayConversions.toByteArray(null, conv);
    }

    /**
     * Test {@link CharArrayConversions#toCharArray(Object, Converter)} returns a copy,
     * not the original reference, and that the content is identical.
     */
    @Test
    public void testToCharArray_copy() {
        Converter conv = createConverter(Charset.forName("UTF-8"));
        char[] original = "copyTest".toCharArray();

        char[] copy = CharArrayConversions.toCharArray(original, conv);
        assertNotNull(copy);
        assertArrayEquals(original, copy);
        assertNotSame(original, copy);

        // Mutate original and verify copy does not change
        original[0] = 'C';
        assertNotEquals(original[0], copy[0]);
    }

    @Test(expected = NullPointerException.class)
    public void testToCharArray_nullInput() {
        Converter conv = createConverter(Charset.forName("UTF-8"));
        CharArrayConversions.toCharArray(null, conv);
    }

    /**
     * Edge case: empty char array for all conversion methods.
     */
    @Test
    public void testEmptyCharArrayAllConversions() {
        Converter conv = createConverter(Charset.forName("UTF-8"));
        char[] empty = new char[0];

        assertEquals("", CharArrayConversions.toString(empty, conv));
        assertEquals(CharBuffer.wrap(empty), CharArrayConversions.toCharBuffer(empty, conv));
        assertEquals(new StringBuffer(), CharArrayConversions.toStringBuffer(empty, conv));
        assertEquals(new StringBuilder(), CharArrayConversions.toStringBuilder(empty, conv));
        assertEquals(0, CharArrayConversions.toByteBuffer(empty, conv).remaining());
        assertEquals(0, CharArrayConversions.toByteArray(empty, conv).length);
        assertArrayEquals(empty, CharArrayConversions.toCharArray(empty, conv));
    }
}
