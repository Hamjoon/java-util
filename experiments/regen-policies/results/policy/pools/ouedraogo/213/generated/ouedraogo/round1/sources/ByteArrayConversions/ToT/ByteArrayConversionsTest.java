package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;

import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class ByteArrayConversionsTest {

    // Helper method to create a Converter with default options (charset = UTF-8)
    private Converter createDefaultConverter() {
        // ConverterOptions has a public no‑arg constructor in the library.
        // The default charset for the options is UTF‑8, which matches StandardCharsets.UTF_8.
        return new Converter(new ConverterOptions());
    }

    /**
     * Test toString(Object, Converter) with a null byte array.
     * Expected: returns StringUtilities.EMPTY (i.e., the empty string).
     */
    @Test
    public void testToString_NullByteArray_ReturnsEmptyString() {
        Converter converter = createDefaultConverter();
        byte[] nullBytes = null;

        String result = ByteArrayConversions.toString(nullBytes, converter);

        assertNotNull("Result should never be null", result);
        assertEquals("Result should be the library's EMPTY constant", StringUtilities.EMPTY, result);
        assertEquals("Result should be an empty string", "", result);
    }

    /**
     * Test toString with a non‑null byte array containing ASCII characters.
     */
    @Test
    public void testToString_AsciiBytes_ReturnsCorrectString() {
        Converter converter = createDefaultConverter();
        byte[] bytes = "Hello World".getBytes(StandardCharsets.UTF_8);

        String result = ByteArrayConversions.toString(bytes, converter);

        assertEquals("Hello World", result);
    }

    /**
     * Test toString with UTF‑8 multibyte characters.
     */
    @Test
    public void testToString_Utf8Multibyte_ReturnsCorrectString() {
        Converter converter = createDefaultConverter();
        String original = "Café 漢字";
        byte[] bytes = original.getBytes(StandardCharsets.UTF_8);

        String result = ByteArrayConversions.toString(bytes, converter);

        assertEquals(original, result);
    }

    /**
     * Test toByteBuffer wraps the exact underlying byte array.
     */
    @Test
    public void testToByteBuffer_WrapsByteArray() {
        Converter converter = createDefaultConverter();
        byte[] data = {1, 2, 3, 4, 5};

        ByteBuffer buffer = ByteArrayConversions.toByteBuffer(data, converter);

        assertNotNull(buffer);
        assertEquals(data.length, buffer.remaining());
        // Verify that the buffer contains the same bytes in order.
        for (byte b : data) {
            assertEquals(b, buffer.get());
        }
        // After reading all bytes, position should be at limit.
        assertEquals(buffer.limit(), buffer.position());
    }

    /**
     * Test toByteBuffer with an empty byte array.
     */
    @Test
    public void testToByteBuffer_EmptyArray() {
        Converter converter = createDefaultConverter();
        byte[] empty = new byte[0];

        ByteBuffer buffer = ByteArrayConversions.toByteBuffer(empty, converter);

        assertNotNull(buffer);
        assertEquals(0, buffer.remaining());
    }

    /**
     * Test toCharBuffer returns a CharBuffer that mirrors the string representation.
     */
    @Test
    public void testToCharBuffer_ProducesCorrectCharBuffer() {
        Converter converter = createDefaultConverter();
        String original = "BufferTest";
        byte[] bytes = original.getBytes(StandardCharsets.UTF_8);

        CharBuffer charBuffer = ByteArrayConversions.toCharBuffer(bytes, converter);

        assertNotNull(charBuffer);
        assertEquals(original.length(), charBuffer.remaining());
        assertEquals(original, charBuffer.toString());
    }

    /**
     * Test toCharArray returns exact character array from the byte data.
     */
    @Test
    public void testToCharArray_ReturnsCorrectArray() {
        Converter converter = createDefaultConverter();
        String original = "CharArray";
        byte[] bytes = original.getBytes(StandardCharsets.UTF_8);

        char[] chars = ByteArrayConversions.toCharArray(bytes, converter);

        assertArrayEquals(original.toCharArray(), chars);
    }

    /**
     * Test toStringBuffer creates a StringBuffer with the correct content.
     */
    @Test
    public void testToStringBuffer_CorrectContent() {
        Converter converter = createDefaultConverter();
        String original = "StringBufferContent";
        byte[] bytes = original.getBytes(StandardCharsets.UTF_8);

        StringBuffer sb = ByteArrayConversions.toStringBuffer(bytes, converter);

        assertNotNull(sb);
        assertEquals(original, sb.toString());
        // Ensure mutability – append something and verify.
        sb.append("-extra");
        assertEquals(original + "-extra", sb.toString());
    }

    /**
     * Test toStringBuilder creates a StringBuilder with the correct content.
     */
    @Test
    public void testToStringBuilder_CorrectContent() {
        Converter converter = createDefaultConverter();
        String original = "StringBuilderContent";
        byte[] bytes = original.getBytes(StandardCharsets.UTF_8);

        StringBuilder sb = ByteArrayConversions.toStringBuilder(bytes, converter);

        assertNotNull(sb);
        assertEquals(original, sb.toString());
        // Ensure mutability – reverse and verify.
        sb.reverse();
        assertEquals(new StringBuilder(original).reverse().toString(), sb.toString());
    }

    /**
     * Edge case: empty byte array should result in empty strings / buffers.
     */
    @Test
    public void testEmptyByteArray_AllConversionsYieldEmpty() {
        Converter converter = createDefaultConverter();
        byte[] empty = new byte[0];

        assertEquals("", ByteArrayConversions.toString(empty, converter));
        assertEquals(0, ByteArrayConversions.toByteBuffer(empty, converter).remaining());
        assertEquals(0, ByteArrayConversions.toCharBuffer(empty, converter).remaining());
        assertEquals(0, ByteArrayConversions.toCharArray(empty, converter).length);
        assertEquals("", ByteArrayConversions.toStringBuffer(empty, converter).toString());
        assertEquals("", ByteArrayConversions.toStringBuilder(empty, converter).toString());
    }

    /**
     * Error scenario: passing an object that is not a byte[] should throw ClassCastException.
     */
    @Test(expected = ClassCastException.class)
    public void testInvalidInput_ClassCastException() {
        Converter converter = createDefaultConverter();
        // Intentionally passing a String – the method casts to (byte[]) and must fail.
        ByteArrayConversions.toString("not a byte array", converter);
    }

    /**
     * Verify that the charset used by ConverterOptions influences the result.
     * This test uses ISO‑8859‑1 to demonstrate the effect.
     */
    @Test
    public void testToString_WithDifferentCharset() {
        // Create ConverterOptions with ISO‑8859‑1 charset.
        ConverterOptions options = new ConverterOptions();
        options.setCharset(Charset.forName("ISO-8859-1"));
        Converter converter = new Converter(options);

        // The character 'ñ' (U+00F1) is 0xF1 in ISO‑8859‑1 but two bytes in UTF‑8.
        byte[] isoBytes = {(byte) 0xF1}; // 'ñ' in ISO‑8859‑1
        String result = ByteArrayConversions.toString(isoBytes, converter);

        assertEquals("ñ", result);
    }
}
