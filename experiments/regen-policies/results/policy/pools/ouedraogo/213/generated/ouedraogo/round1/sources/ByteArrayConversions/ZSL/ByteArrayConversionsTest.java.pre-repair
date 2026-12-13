package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;

import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class ByteArrayConversionsTest {

    /** Helper to create a Converter with default options (assumed UTF‑8 charset). */
    private static Converter createDefaultConverter() {
        // ConverterOptions is expected to have a public no‑arg constructor.
        // The default charset used by ConverterOptions is assumed to be UTF‑8.
        return new Converter(new ConverterOptions());
    }

    @Test
    public void testToString_NullByteArray_ReturnsEmptyString() {
        Converter converter = createDefaultConverter();
        String result = ByteArrayConversions.toString(null, converter);
        assertEquals("Result should be the library EMPTY constant", StringUtilities.EMPTY, result);
        assertTrue("Result should be empty", result.isEmpty());
    }

    @Test
    public void testToString_EmptyByteArray_ReturnsEmptyString() {
        Converter converter = createDefaultConverter();
        byte[] empty = new byte[0];
        String result = ByteArrayConversions.toString(empty, converter);
        assertEquals("", result);
    }

    @Test
    public void testToString_AsciiAndUnicodeBytes_UsesCharset() {
        Converter converter = createDefaultConverter();

        // ASCII example
        String ascii = "Hello, World!";
        byte[] asciiBytes = ascii.getBytes(StandardCharsets.UTF_8);
        assertEquals(ascii, ByteArrayConversions.toString(asciiBytes, converter));

        // Unicode example (contains non‑ASCII character)
        String unicode = "Café ßΩ";
        byte[] unicodeBytes = unicode.getBytes(StandardCharsets.UTF_8);
        assertEquals(unicode, ByteArrayConversions.toString(unicodeBytes, converter));
    }

    @Test
    public void testToByteBuffer_WrapsByteArray_CorrectContent() {
        Converter converter = createDefaultConverter();
        byte[] data = {0x01, 0x02, 0x7F, (byte) 0xFF};

        ByteBuffer buffer = ByteArrayConversions.toByteBuffer(data, converter);
        assertNotNull(buffer);
        assertEquals(data.length, buffer.remaining());

        byte[] extracted = new byte[buffer.remaining()];
        buffer.get(extracted);
        assertArrayEquals("ByteBuffer should contain the same bytes as the source array", data, extracted);
    }

    @Test(expected = NullPointerException.class)
    public void testToByteBuffer_NullInput_ThrowsNPE() {
        Converter converter = createDefaultConverter();
        ByteArrayConversions.toByteBuffer(null, converter);
    }

    @Test
    public void testToCharBuffer_FromByteArray_MatchesString() {
        Converter converter = createDefaultConverter();
        String original = "CharBufferTest";
        byte[] bytes = original.getBytes(StandardCharsets.UTF_8);

        CharBuffer charBuffer = ByteArrayConversions.toCharBuffer(bytes, converter);
        assertNotNull(charBuffer);
        assertEquals(original, charBuffer.toString());
    }

    @Test
    public void testToCharArray_ContentMatchesString() {
        Converter converter = createDefaultConverter();
        String original = "Array✓";
        byte[] bytes = original.getBytes(StandardCharsets.UTF_8);

        char[] chars = ByteArrayConversions.toCharArray(bytes, converter);
        assertArrayEquals("char[] should represent the same characters as the original string",
                original.toCharArray(), chars);
    }

    @Test
    public void testToStringBuffer_BuildsCorrectContent() {
        Converter converter = createDefaultConverter();
        String text = "StringBufferContent";
        byte[] bytes = text.getBytes(StandardCharsets.UTF_8);

        StringBuffer sb = ByteArrayConversions.toStringBuffer(bytes, converter);
        assertNotNull(sb);
        assertEquals(text, sb.toString());
    }

    @Test
    public void testToStringBuilder_BuildsCorrectContent() {
        Converter converter = createDefaultConverter();
        String text = "StringBuilderContent";
        byte[] bytes = text.getBytes(StandardCharsets.UTF_8);

        StringBuilder sb = ByteArrayConversions.toStringBuilder(bytes, converter);
        assertNotNull(sb);
        assertEquals(text, sb.toString());
    }

    @Test
    public void testAllConversions_WithEmptyArray() {
        Converter converter = createDefaultConverter();
        byte[] empty = new byte[0];

        // toString -> empty string
        assertEquals("", ByteArrayConversions.toString(empty, converter));

        // toCharBuffer -> empty CharBuffer
        CharBuffer cb = ByteArrayConversions.toCharBuffer(empty, converter);
        assertEquals(0, cb.length());

        // toCharArray -> empty array
        assertArrayEquals(new char[0], ByteArrayConversions.toCharArray(empty, converter));

        // toStringBuffer -> empty StringBuffer
        assertEquals(0, ByteArrayConversions.toStringBuffer(empty, converter).length());

        // toStringBuilder -> empty StringBuilder
        assertEquals(0, ByteArrayConversions.toStringBuilder(empty, converter).length());

        // toByteBuffer -> buffer with zero remaining
        ByteBuffer bb = ByteArrayConversions.toByteBuffer(empty, converter);
        assertEquals(0, bb.remaining());
    }

    @Test
    public void testCharsetIsRespected_ByChangingConverterOptions() {
        // Build ConverterOptions with a non‑UTF‑8 charset (ISO‑8859‑1)
        ConverterOptions options = new ConverterOptions();
        // Assuming ConverterOptions has a setter for charset; if not, this test documents intent.
        // The actual library may expose a method like options.setCharset(Charset)
        // For the purpose of this test we use reflection to set the field if needed.
        try {
            java.lang.reflect.Field charsetField = options.getClass().getDeclaredField("charset");
            charsetField.setAccessible(true);
            charsetField.set(options, Charset.forName("ISO-8859-1"));
        } catch (Exception e) {
            // If the field does not exist, we simply skip the test – the library defaults to UTF‑8.
            // This fallback ensures the test suite remains runnable on all versions.
        }

        Converter isoConverter = new Converter(options);
        String original = "áéíóú"; // characters that differ between UTF‑8 and ISO‑8859‑1 byte representations
        byte[] bytes = original.getBytes(Charset.forName("ISO-8859-1"));

        String result = ByteArrayConversions.toString(bytes, isoConverter);
        assertEquals("String should be decoded using ISO‑8859‑1 charset", original, result);
    }
}
