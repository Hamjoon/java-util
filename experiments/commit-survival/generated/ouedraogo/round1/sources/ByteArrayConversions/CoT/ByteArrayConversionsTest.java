package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;

import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.Charset;
import java.util.Arrays;

import static org.junit.Assert.*;

public class ByteArrayConversionsTest {

    /* ----------------------------------------------------------------------
     * Helper – creates a Converter with default options (charset UTF‑8 expected)
     * ---------------------------------------------------------------------- */
    private Converter createDefaultConverter() {
        // ConverterOptions is assumed to have a public no‑arg constructor.
        // The default charset used by ConverterOptions is expected to be UTF‑8.
        return new Converter(new ConverterOptions());
    }

    /* ----------------------------------------------------------------------
     * List of public (package‑private static) methods in ByteArrayConversions
     * ---------------------------------------------------------------------- */
    // static String  toString(Object from, Converter converter)
    // static ByteBuffer toByteBuffer(Object from, Converter converter)
    // static CharBuffer toCharBuffer(Object from, Converter converter)
    // static char[] toCharArray(Object from, Converter converter)
    // static StringBuffer toStringBuffer(Object from, Converter converter)
    // static StringBuilder toStringBuilder(Object from, Converter converter)

    /* ----------------------------------------------------------------------
     * BASIC FUNCTIONALITY TESTS
     * ---------------------------------------------------------------------- */

    @Test
    public void testToString_WithValidBytes_ReturnsCorrectString() {
        byte[] data = "hello".getBytes(Charset.forName("UTF-8"));
        Converter conv = createDefaultConverter();

        String result = ByteArrayConversions.toString(data, conv);
        assertEquals("hello", result);
    }

    @Test
    public void testToString_WithNullByteArray_ReturnsEmptyString() {
        Converter conv = createDefaultConverter();

        String result = ByteArrayConversions.toString(null, conv);
        assertEquals(StringUtilities.EMPTY, result);
        assertTrue(result.isEmpty());
    }

    @Test
    public void testToByteBuffer_WrapsByteArray() {
        byte[] data = {1, 2, 3, 4};
        Converter conv = createDefaultConverter();

        ByteBuffer buffer = ByteArrayConversions.toByteBuffer(data, conv);
        assertNotNull(buffer);
        assertEquals(data.length, buffer.remaining());
        byte[] extracted = new byte[buffer.remaining()];
        buffer.get(extracted);
        assertArrayEquals(data, extracted);
    }

    @Test
    public void testToCharBuffer_WrapsStringRepresentation() {
        byte[] data = "AB".getBytes(Charset.forName("UTF-8"));
        Converter conv = createDefaultConverter();

        CharBuffer charBuffer = ByteArrayConversions.toCharBuffer(data, conv);
        assertNotNull(charBuffer);
        assertEquals("AB", charBuffer.toString());
    }

    @Test
    public void testToCharArray_ReturnsCharArrayFromBytes() {
        byte[] data = "xyz".getBytes(Charset.forName("UTF-8"));
        Converter conv = createDefaultConverter();

        char[] chars = ByteArrayConversions.toCharArray(data, conv);
        assertArrayEquals(new char[]{'x', 'y', 'z'}, chars);
    }

    @Test
    public void testToStringBuffer_ReturnsStringBufferWithCorrectContent() {
        byte[] data = "buffer".getBytes(Charset.forName("UTF-8"));
        Converter conv = createDefaultConverter();

        StringBuffer sb = ByteArrayConversions.toStringBuffer(data, conv);
        assertNotNull(sb);
        assertEquals("buffer", sb.toString());
    }

    @Test
    public void testToStringBuilder_ReturnsStringBuilderWithCorrectContent() {
        byte[] data = "builder".getBytes(Charset.forName("UTF-8"));
        Converter conv = createDefaultConverter();

        StringBuilder sb = ByteArrayConversions.toStringBuilder(data, conv);
        assertNotNull(sb);
        assertEquals("builder", sb.toString());
    }

    /* ----------------------------------------------------------------------
     * EDGE CASES & EXCEPTION TESTS
     * ---------------------------------------------------------------------- */

    @Test
    public void testToString_WithEmptyByteArray_ReturnsEmptyString() {
        byte[] data = new byte[0];
        Converter conv = createDefaultConverter();

        String result = ByteArrayConversions.toString(data, conv);
        assertEquals("", result);
        assertTrue(result.isEmpty());
    }

    @Test
    public void testToString_WithMultiByteCharacters_ReturnsCorrectString() {
        // Unicode character € (Euro sign) = 0xE2 0x82 0xAC in UTF‑8
        byte[] data = new byte[]{ (byte)0xE2, (byte)0x82, (byte)0xAC };
        Converter conv = createDefaultConverter();

        String result = ByteArrayConversions.toString(data, conv);
        assertEquals("€", result);
    }

    @Test
    public void testToByteBuffer_WithEmptyArray_ReturnsEmptyBuffer() {
        byte[] data = new byte[0];
        Converter conv = createDefaultConverter();

        ByteBuffer buffer = ByteArrayConversions.toByteBuffer(data, conv);
        assertNotNull(buffer);
        assertEquals(0, buffer.remaining());
    }

    @Test
    public void testToCharBuffer_WithEmptyArray_ReturnsEmptyCharBuffer() {
        byte[] data = new byte[0];
        Converter conv = createDefaultConverter();

        CharBuffer charBuffer = ByteArrayConversions.toCharBuffer(data, conv);
        assertNotNull(charBuffer);
        assertEquals(0, charBuffer.length());
    }

    @Test
    public void testToCharArray_WithEmptyArray_ReturnsEmptyCharArray() {
        byte[] data = new byte[0];
        Converter conv = createDefaultConverter();

        char[] chars = ByteArrayConversions.toCharArray(data, conv);
        assertNotNull(chars);
        assertEquals(0, chars.length);
    }

    @Test
    public void testToStringBuffer_WithEmptyArray_ReturnsEmptyStringBuffer() {
        byte[] data = new byte[0];
        Converter conv = createDefaultConverter();

        StringBuffer sb = ByteArrayConversions.toStringBuffer(data, conv);
        assertNotNull(sb);
        assertEquals("", sb.toString());
    }

    @Test
    public void testToStringBuilder_WithEmptyArray_ReturnsEmptyStringBuilder() {
        byte[] data = new byte[0];
        Converter conv = createDefaultConverter();

        StringBuilder sb = ByteArrayConversions.toStringBuilder(data, conv);
        assertNotNull(sb);
        assertEquals("", sb.toString());
    }

    @Test(expected = ClassCastException.class)
    public void testToString_WithNonByteArray_ThrowsClassCastException() {
        String notBytes = "I am not a byte array";
        Converter conv = createDefaultConverter();

        // This should throw ClassCastException because the method casts to byte[]
        ByteArrayConversions.toString(notBytes, conv);
    }

    @Test(expected = ClassCastException.class)
    public void testToByteBuffer_WithNonByteArray_ThrowsClassCastException() {
        Integer notBytes = 12345;
        Converter conv = createDefaultConverter();

        ByteArrayConversions.toByteBuffer(notBytes, conv);
    }

    @Test(expected = ClassCastException.class)
    public void testToCharBuffer_WithNonByteArray_ThrowsClassCastException() {
        Object notBytes = new Object();
        Converter conv = createDefaultConverter();

        ByteArrayConversions.toCharBuffer(notBytes, conv);
    }

    @Test(expected = ClassCastException.class)
    public void testToCharArray_WithNonByteArray_ThrowsClassCastException() {
        Double notBytes = 3.14;
        Converter conv = createDefaultConverter();

        ByteArrayConversions.toCharArray(notBytes, conv);
    }

    @Test(expected = ClassCastException.class)
    public void testToStringBuffer_WithNonByteArray_ThrowsClassCastException() {
        Long notBytes = 999L;
        Converter conv = createDefaultConverter();

        ByteArrayConversions.toStringBuffer(notBytes, conv);
    }

    @Test(expected = ClassCastException.class)
    public void testToStringBuilder_WithNonByteArray_ThrowsClassCastException() {
        Boolean notBytes = Boolean.TRUE;
        Converter conv = createDefaultConverter();

        ByteArrayConversions.toStringBuilder(notBytes, conv);
    }

    /* ----------------------------------------------------------------------
     * Additional sanity checks – ensure that the returned mutable objects
     * are independent from the original byte array.
     * ---------------------------------------------------------------------- */

    @Test
    public void testStringBuilderIsIndependentFromOriginalArray() {
        byte[] data = "mutable".getBytes(Charset.forName("UTF-8"));
        Converter conv = createDefaultConverter();

        StringBuilder sb = ByteArrayConversions.toStringBuilder(data, conv);
        sb.append("X");
        assertEquals("mutableX", sb.toString());

        // original byte array must stay unchanged
        String original = new String(data, Charset.forName("UTF-8"));
        assertEquals("mutable", original);
    }

    @Test
    public void testStringBufferIsIndependentFromOriginalArray() {
        byte[] data = "buf".getBytes(Charset.forName("UTF-8"));
        Converter conv = createDefaultConverter();

        StringBuffer sb = ByteArrayConversions.toStringBuffer(data, conv);
        sb.append("Y");
        assertEquals("bufY", sb.toString());

        // original byte array remains unchanged
        assertEquals("buf", new String(data, Charset.forName("UTF-8")));
    }
}
