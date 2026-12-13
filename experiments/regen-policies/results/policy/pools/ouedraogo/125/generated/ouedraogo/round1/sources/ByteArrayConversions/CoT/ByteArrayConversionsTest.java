package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.StringUtilities;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.Charset;
import org.junit.Test;
import static org.junit.Assert.*;

public class ByteArrayConversionsTest {

    /** Helper to create a default Converter (uses default Charset). */
    private static Converter createDefaultConverter() {
        // ConverterOptions has a default constructor; we rely on its defaults (UTF‑8/charset).
        ConverterOptions options = new ConverterOptions();
        return new Converter(options);
    }

    // -------------------------------------------------------------------------
    // Public method signatures extracted from ByteArrayConversions
    // -------------------------------------------------------------------------
    // static String toString(Object from, Converter converter)
    // static ByteBuffer toByteBuffer(Object from, Converter converter)
    // static CharBuffer toCharBuffer(Object from, Converter converter)
    // static char[] toCharArray(Object from, Converter converter)
    // static StringBuffer toStringBuffer(Object from, Converter converter)
    // static StringBuilder toStringBuilder(Object from, Converter converter)

    // -------------------------------------------------------------------------
    // Basic functionality tests
    // -------------------------------------------------------------------------

    @Test
    public void testToString_NormalBytes() {
        byte[] data = "Hello, World!".getBytes(Charset.forName("UTF-8"));
        Converter converter = createDefaultConverter();
        String result = ByteArrayConversions.toString(data, converter);
        assertEquals("Hello, World!", result);
    }

    @Test
    public void testToString_NullBytes() {
        Converter converter = createDefaultConverter();
        String result = ByteArrayConversions.toString(null, converter);
        assertEquals(StringUtilities.EMPTY, result);
    }

    @Test
    public void testToString_EmptyBytes() {
        byte[] data = new byte[0];
        Converter converter = createDefaultConverter();
        String result = ByteArrayConversions.toString(data, converter);
        assertEquals("", result);
    }

    @Test
    public void testToByteBuffer_WrapsArray() {
        byte[] data = {1, 2, 3, 4, 5};
        Converter converter = createDefaultConverter();
        ByteBuffer buffer = ByteArrayConversions.toByteBuffer(data, converter);
        assertNotNull(buffer);
        assertEquals(data.length, buffer.remaining());
        byte[] extracted = new byte[buffer.remaining()];
        buffer.get(extracted);
        assertArrayEquals(data, extracted);
    }

    @Test
    public void testToByteBuffer_EmptyArray() {
        byte[] data = new byte[0];
        Converter converter = createDefaultConverter();
        ByteBuffer buffer = ByteArrayConversions.toByteBuffer(data, converter);
        assertNotNull(buffer);
        assertEquals(0, buffer.remaining());
    }

    @Test
    public void testToCharBuffer_ConvertsToString() {
        byte[] data = "abcd".getBytes(Charset.forName("UTF-8"));
        Converter converter = createDefaultConverter();
        CharBuffer charBuffer = ByteArrayConversions.toCharBuffer(data, converter);
        assertNotNull(charBuffer);
        assertEquals("abcd", charBuffer.toString());
    }

    @Test
    public void testToCharArray_MatchesStringChars() {
        byte[] data = "xyz".getBytes(Charset.forName("UTF-8"));
        Converter converter = createDefaultConverter();
        char[] chars = ByteArrayConversions.toCharArray(data, converter);
        assertArrayEquals(new char[]{'x', 'y', 'z'}, chars);
    }

    @Test
    public void testToStringBuffer_ProducesEqualStringBuffer() {
        byte[] data = "buffer".getBytes(Charset.forName("UTF-8"));
        Converter converter = createDefaultConverter();
        StringBuffer sb = ByteArrayConversions.toStringBuffer(data, converter);
        assertNotNull(sb);
        assertEquals("buffer", sb.toString());
    }

    @Test
    public void testToStringBuilder_ProducesEqualStringBuilder() {
        byte[] data = "builder".getBytes(Charset.forName("UTF-8"));
        Converter converter = createDefaultConverter();
        StringBuilder sb = ByteArrayConversions.toStringBuilder(data, converter);
        assertNotNull(sb);
        assertEquals("builder", sb.toString());
    }

    // -------------------------------------------------------------------------
    // Edge case & exception handling tests
    // -------------------------------------------------------------------------

    @Test(expected = ClassCastException.class)
    public void testToString_NonByteArrayInput() {
        Converter converter = createDefaultConverter();
        // Passing a String where a byte[] is expected should cause a ClassCastException
        ByteArrayConversions.toString("not a byte array", converter);
    }

    @Test(expected = ClassCastException.class)
    public void testToByteBuffer_NonByteArrayInput() {
        Converter converter = createDefaultConverter();
        ByteArrayConversions.toByteBuffer("oops", converter);
    }

    @Test(expected = NullPointerException.class)
    public void testToString_NullConverter() {
        byte[] data = "test".getBytes(Charset.forName("UTF-8"));
        ByteArrayConversions.toString(data, null);
    }

    @Test(expected = NullPointerException.class)
    public void testToByteBuffer_NullConverter() {
        byte[] data = {10, 20};
        ByteArrayConversions.toByteBuffer(data, null);
    }

    @Test(expected = NullPointerException.class)
    public void testToCharBuffer_NullConverter() {
        byte[] data = "abc".getBytes(Charset.forName("UTF-8"));
        ByteArrayConversions.toCharBuffer(data, null);
    }

    @Test(expected = NullPointerException.class)
    public void testToCharArray_NullConverter() {
        byte[] data = "def".getBytes(Charset.forName("UTF-8"));
        ByteArrayConversions.toCharArray(data, null);
    }

    @Test(expected = NullPointerException.class)
    public void testToStringBuffer_NullConverter() {
        byte[] data = "ghi".getBytes(Charset.forName("UTF-8"));
        ByteArrayConversions.toStringBuffer(data, null);
    }

    @Test(expected = NullPointerException.class)
    public void testToStringBuilder_NullConverter() {
        byte[] data = "jkl".getBytes(Charset.forName("UTF-8"));
        ByteArrayConversions.toStringBuilder(data, null);
    }

    @Test
    public void testToString_NonAsciiBytes() {
        // UTF‑8 bytes for characters with multi‑byte representation
        byte[] data = "Привет".getBytes(Charset.forName("UTF-8"));
        Converter converter = createDefaultConverter();
        String result = ByteArrayConversions.toString(data, converter);
        assertEquals("Привет", result);
    }

    @Test
    public void testToCharBuffer_EmptyInput() {
        byte[] data = new byte[0];
        Converter converter = createDefaultConverter();
        CharBuffer cb = ByteArrayConversions.toCharBuffer(data, converter);
        assertNotNull(cb);
        assertEquals(0, cb.length());
    }
}
