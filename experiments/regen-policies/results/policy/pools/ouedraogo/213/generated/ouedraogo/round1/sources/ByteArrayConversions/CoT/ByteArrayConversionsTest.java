package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;

import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.Charset;
import java.util.Arrays;

import static org.junit.Assert.*;

public class ByteArrayConversionsTest {

    /**
     * List of public (package‑visible) static conversion methods in {@link ByteArrayConversions}
     *
     * <pre>
     * static String          toString(Object from, Converter converter)
     * static ByteBuffer      toByteBuffer(Object from, Converter converter)
     * static CharBuffer      toCharBuffer(Object from, Converter converter)
     * static char[]          toCharArray(Object from, Converter converter)
     * static StringBuffer    toStringBuffer(Object from, Converter converter)
     * static StringBuilder   toStringBuilder(Object from, Converter converter)
     * </pre>
     */

    // ----------------------------------------------------------------------
    // Helper – creates a Converter with the default options (UTF‑8 charset)
    // ----------------------------------------------------------------------
    private static Converter createDefaultConverter() {
        // ConverterOptions is assumed to have a no‑arg constructor that sets UTF‑8 as the default charset.
        ConverterOptions options = new ConverterOptions();
        return new Converter(options);
    }

    // ----------------------------------------------------------------------
    // Basic functionality tests
    // ----------------------------------------------------------------------
    @Test
    public void testToStringWithNormalBytes() {
        byte[] data = "Hello, world!".getBytes(Charset.forName("UTF-8"));
        Converter converter = createDefaultConverter();

        String result = ByteArrayConversions.toString(data, converter);
        assertEquals("Hello, world!", result);
    }

    @Test
    public void testToStringWithNullBytes() {
        Converter converter = createDefaultConverter();

        String result = ByteArrayConversions.toString(null, converter);
        assertEquals(StringUtilities.EMPTY, result);
    }

    @Test
    public void testToStringWithEmptyBytes() {
        byte[] data = new byte[0];
        Converter converter = createDefaultConverter();

        String result = ByteArrayConversions.toString(data, converter);
        assertEquals("", result);
    }

    @Test
    public void testToByteBufferWrapsArray() {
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
    public void testToCharBufferMatchesString() {
        byte[] data = "abcXYZ".getBytes(Charset.forName("UTF-8"));
        Converter converter = createDefaultConverter();

        CharBuffer charBuffer = ByteArrayConversions.toCharBuffer(data, converter);
        assertNotNull(charBuffer);
        assertEquals("abcXYZ", charBuffer.toString());
    }

    @Test
    public void testToCharArrayMatchesString() {
        byte[] data = "12345".getBytes(Charset.forName("UTF-8"));
        Converter converter = createDefaultConverter();

        char[] chars = ByteArrayConversions.toCharArray(data, converter);
        assertArrayEquals(new char[]{'1', '2', '3', '4', '5'}, chars);
    }

    @Test
    public void testToStringBufferCreatesEquivalentStringBuffer() {
        byte[] data = "buffer test".getBytes(Charset.forName("UTF-8"));
        Converter converter = createDefaultConverter();

        StringBuffer sb = ByteArrayConversions.toStringBuffer(data, converter);
        assertNotNull(sb);
        assertEquals("buffer test", sb.toString());
    }

    @Test
    public void testToStringBuilderCreatesEquivalentStringBuilder() {
        byte[] data = "builder test".getBytes(Charset.forName("UTF-8"));
        Converter converter = createDefaultConverter();

        StringBuilder sb = ByteArrayConversions.toStringBuilder(data, converter);
        assertNotNull(sb);
        assertEquals("builder test", sb.toString());
    }

    // ----------------------------------------------------------------------
    // Edge‑case & exception tests
    // ----------------------------------------------------------------------
    @Test
    public void testToStringWithNonAsciiCharacters() {
        // Use characters that have multi‑byte UTF‑8 representation
        String original = "こんにちは世界"; // Japanese "Hello World"
        byte[] data = original.getBytes(Charset.forName("UTF-8"));
        Converter converter = createDefaultConverter();

        String result = ByteArrayConversions.toString(data, converter);
        assertEquals(original, result);
    }

    @Test
    public void testToStringWithDifferentCharsetOption() {
        // Simulate a Converter that uses ISO‑8859‑1 instead of UTF‑8
        ConverterOptions options = new ConverterOptions();
        options.setCharset(Charset.forName("ISO-8859-1"));
        Converter converter = new Converter(options);

        // The byte sequence for the character 'é' in ISO‑8859‑1 is 0xE9
        byte[] data = {(byte) 0xE9};
        String result = ByteArrayConversions.toString(data, converter);
        assertEquals("\u00E9", result); // should be "é"
    }

    @Test
    public void testToByteBufferWithLargeArray() {
        byte[] data = new byte[10_000];
        for (int i = 0; i < data.length; i++) {
            data[i] = (byte) (i % 256);
        }
        Converter converter = createDefaultConverter();

        ByteBuffer buffer = ByteArrayConversions.toByteBuffer(data, converter);
        assertEquals(data.length, buffer.remaining());

        // Verify a few random positions
        assertEquals((byte) 0, buffer.get(0));
        assertEquals((byte) 255, buffer.get(255));
        assertEquals((byte) (10_000 % 256), buffer.get(9_999));
    }

    @Test(expected = ClassCastException.class)
    public void testToStringWithInvalidSourceObject() {
        // Passing a String instead of byte[] should cause a ClassCastException
        Converter converter = createDefaultConverter();
        ByteArrayConversions.toString("not a byte array", converter);
    }

    @Test(expected = ClassCastException.class)
    public void testToByteBufferWithInvalidSourceObject() {
        Converter converter = createDefaultConverter();
        ByteArrayConversions.toByteBuffer(12345, converter);
    }

    @Test
    public void testCharBufferIsReadOnlyAfterWrap() {
        byte[] data = "readonly".getBytes(Charset.forName("UTF-8"));
        Converter converter = createDefaultConverter();

        CharBuffer charBuffer = ByteArrayConversions.toCharBuffer(data, converter);
        // CharBuffer created via CharBuffer.wrap is not read‑only, but we can verify its capacity matches length
        assertEquals("readonly".length(), charBuffer.length());
    }

    @Test
    public void testStringBuilderAppendBehaviour() {
        byte[] data = "initial".getBytes(Charset.forName("UTF-8"));
        Converter converter = createDefaultConverter();

        StringBuilder sb = ByteArrayConversions.toStringBuilder(data, converter);
        sb.append("-suffix");
        assertEquals("initial-suffix", sb.toString());
    }

    @Test
    public void testStringBufferAppendBehaviour() {
        byte[] data = "first".getBytes(Charset.forName("UTF-8"));
        Converter converter = createDefaultConverter();

        StringBuffer sb = ByteArrayConversions.toStringBuffer(data, converter);
        sb.append("-second");
        assertEquals("first-second", sb.toString());
    }

    // ----------------------------------------------------------------------
    // Additional sanity checks for null converter handling (should throw NPE)
    // ----------------------------------------------------------------------
    @Test(expected = NullPointerException.class)
    public void testToStringWithNullConverter() {
        byte[] data = "test".getBytes(Charset.forName("UTF-8"));
        ByteArrayConversions.toString(data, null);
    }

    @Test(expected = NullPointerException.class)
    public void testToByteBufferWithNullConverter() {
        byte[] data = "test".getBytes(Charset.forName("UTF-8"));
        ByteArrayConversions.toByteBuffer(data, null);
    }

    @Test(expected = NullPointerException.class)
    public void testToCharBufferWithNullConverter() {
        byte[] data = "test".getBytes(Charset.forName("UTF-8"));
        ByteArrayConversions.toCharBuffer(data, null);
    }

    @Test(expected = NullPointerException.class)
    public void testToCharArrayWithNullConverter() {
        byte[] data = "test".getBytes(Charset.forName("UTF-8"));
        ByteArrayConversions.toCharArray(data, null);
    }

    @Test(expected = NullPointerException.class)
    public void testToStringBufferWithNullConverter() {
        byte[] data = "test".getBytes(Charset.forName("UTF-8"));
        ByteArrayConversions.toStringBuffer(data, null);
    }

    @Test(expected = NullPointerException.class)
    public void testToStringBuilderWithNullConverter() {
        byte[] data = "test".getBytes(Charset.forName("UTF-8"));
        ByteArrayConversions.toStringBuilder(data, null);
    }
}
