package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.StringUtilities;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import org.junit.Test;
import static org.junit.Assert.*;

public class ByteArrayConversionsTest {

    /** Helper method to create a Converter with a known charset (UTF‑8). */
    private static Converter createUtf8Converter() {
        // ConverterOptions is assumed to have a default constructor and a setter for charset.
        // If such a setter does not exist, the default charset of the options is expected to be UTF‑8.
        ConverterOptions options = new ConverterOptions();
        // Try to set the charset via reflection only if a setter is not publicly available.
        try {
            // Look for a method named setCharset(Charset) or a field named charset.
            java.lang.reflect.Method m = options.getClass().getMethod("setCharset", Charset.class);
            m.invoke(options, StandardCharsets.UTF_8);
        } catch (Exception ignored) {
            // If the method does not exist we assume the default charset is already UTF‑8.
        }
        return new Converter(options);
    }

    @Test
    public void testToString_NullByteArray_ReturnsEmptyString() {
        Converter converter = createUtf8Converter();
        byte[] input = null;
        String result = ByteArrayConversions.toString(input, converter);
        assertEquals("When input byte[] is null the method should return StringUtilities.EMPTY",
                StringUtilities.EMPTY, result);
    }

    @Test
    public void testToString_EmptyByteArray_ReturnsEmptyString() {
        Converter converter = createUtf8Converter();
        byte[] input = new byte[0];
        String result = ByteArrayConversions.toString(input, converter);
        assertEquals("Empty byte array should produce an empty string", "", result);
    }

    @Test
    public void testToString_SimpleAscii_ReturnsCorrectString() {
        Converter converter = createUtf8Converter();
        byte[] input = "Hello World".getBytes(StandardCharsets.UTF_8);
        String result = ByteArrayConversions.toString(input, converter);
        assertEquals("ASCII bytes should be converted to the same string", "Hello World", result);
    }

    @Test
    public void testToString_UnicodeCharacters_ReturnsCorrectString() {
        Converter converter = createUtf8Converter();
        String original = "Café ☕️ 漢字";
        byte[] input = original.getBytes(StandardCharsets.UTF_8);
        String result = ByteArrayConversions.toString(input, converter);
        assertEquals("Unicode characters must survive the conversion", original, result);
    }

    @Test
    public void testToByteBuffer_WrapsArrayCorrectly() {
        Converter converter = createUtf8Converter();
        byte[] input = {1, 2, 3, 4, 5};
        ByteBuffer buffer = ByteArrayConversions.toByteBuffer(input, converter);
        assertNotNull("ByteBuffer should not be null", buffer);
        assertEquals("ByteBuffer capacity must match array length", input.length, buffer.capacity());
        // Verify content
        for (int i = 0; i < input.length; i++) {
            assertEquals("Byte at position " + i + " must match", input[i], buffer.get(i));
        }
        // Ensure the buffer's position is at the start (0)
        assertEquals("ByteBuffer position should be 0 after wrapping", 0, buffer.position());
    }

    @Test
    public void testToCharBuffer_UsesStringConversion() {
        Converter converter = createUtf8Converter();
        String original = "BufferTest";
        byte[] input = original.getBytes(StandardCharsets.UTF_8);
        CharBuffer charBuffer = ByteArrayConversions.toCharBuffer(input, converter);
        assertNotNull("CharBuffer should not be null", charBuffer);
        assertEquals("CharBuffer length must equal original string length",
                original.length(), charBuffer.length());
        assertEquals("CharBuffer content must equal original string",
                original, charBuffer.toString());
    }

    @Test
    public void testToCharArray_ProducesCorrectArray() {
        Converter converter = createUtf8Converter();
        String original = "CharArray✓";
        byte[] input = original.getBytes(StandardCharsets.UTF_8);
        char[] chars = ByteArrayConversions.toCharArray(input, converter);
        assertNotNull("Char array must not be null", chars);
        assertArrayEquals("Char array content must match original string".toCharArray(),
                chars);
    }

    @Test
    public void testToStringBuffer_ProducesEquivalentStringBuffer() {
        Converter converter = createUtf8Converter();
        String original = "StringBufferContent";
        byte[] input = original.getBytes(StandardCharsets.UTF_8);
        StringBuffer sb = ByteArrayConversions.toStringBuffer(input, converter);
        assertNotNull("StringBuffer must not be null", sb);
        assertEquals("StringBuffer content must equal original string", original, sb.toString());
    }

    @Test
    public void testToStringBuilder_ProducesEquivalentStringBuilder() {
        Converter converter = createUtf8Converter();
        String original = "StringBuilderContent";
        byte[] input = original.getBytes(StandardCharsets.UTF_8);
        StringBuilder sb = ByteArrayConversions.toStringBuilder(input, converter);
        assertNotNull("StringBuilder must not be null", sb);
        assertEquals("StringBuilder content must equal original string", original, sb.toString());
    }

    @Test
    public void testAllConversions_WithEmptyArray() {
        Converter converter = createUtf8Converter();
        byte[] empty = new byte[0];

        assertEquals("toString on empty array", "", ByteArrayConversions.toString(empty, converter));
        assertEquals("toCharArray on empty array length", 0, ByteArrayConversions.toCharArray(empty, converter).length);
        assertEquals("toCharBuffer on empty array length", 0, ByteArrayConversions.toCharBuffer(empty, converter).length());
        assertEquals("toStringBuffer on empty array length", 0, ByteArrayConversions.toStringBuffer(empty, converter).length());
        assertEquals("toStringBuilder on empty array length", 0, ByteArrayConversions.toStringBuilder(empty, converter).length());
        assertEquals("toByteBuffer capacity on empty array", 0, ByteArrayConversions.toByteBuffer(empty, converter).capacity());
    }
}
