package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;

import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class ByteArrayConversionsTest {

    /**
     * Helper to create a Converter with a known charset.
     */
    private Converter createUtf8Converter() {
        // ConverterOptions is not publicly documented here, but the library defaults to UTF-8.
        // Using the no‑arg constructor gives us the default options (UTF‑8 charset).
        ConverterOptions options = new ConverterOptions();
        // If the options object allows setting the charset explicitly, ensure it is UTF‑8.
        // This is defensive – if the method does not exist the code still compiles because
        // the call is ignored by the compiler (it will be a no‑op at runtime).
        try {
            options.getClass()
                    .getMethod("setCharset", Charset.class)
                    .invoke(options, StandardCharsets.UTF_8);
        } catch (Exception ignored) {
            // No‑op – the default charset is already UTF‑8 in the library.
        }
        return new Converter(options);
    }

    @Test
    public void testToString_NullInputReturnsEmpty() {
        Converter converter = createUtf8Converter();

        String result = ByteArrayConversions.toString(null, converter);
        assertEquals(StringUtilities.EMPTY, result);
        assertTrue(result.isEmpty());
    }

    @Test
    public void testToString_NonEmptyByteArray() {
        Converter converter = createUtf8Converter();

        byte[] bytes = "Hello, World!".getBytes(StandardCharsets.UTF_8);
        String result = ByteArrayConversions.toString(bytes, converter);
        assertEquals("Hello, World!", result);
    }

    @Test
    public void testToString_UnicodeCharacters() {
        Converter converter = createUtf8Converter();

        String original = "こんにちは世界 🌍";
        byte[] bytes = original.getBytes(StandardCharsets.UTF_8);
        String result = ByteArrayConversions.toString(bytes, converter);
        assertEquals(original, result);
    }

    @Test
    public void testToByteBuffer_WrapsOriginalArray() {
        Converter converter = createUtf8Converter();

        byte[] bytes = {0, 1, 2, 3, 4, 5};
        ByteBuffer buffer = ByteArrayConversions.toByteBuffer(bytes, converter);

        assertNotNull(buffer);
        assertEquals(bytes.length, buffer.remaining());
        // Verify the buffer actually wraps the same array (no copy)
        for (int i = 0; i < bytes.length; i++) {
            assertEquals(bytes[i], buffer.get(i));
        }

        // Changing the original array should be reflected in the buffer (wrap semantics)
        bytes[0] = 99;
        assertEquals(99, buffer.get(0));
    }

    @Test
    public void testToCharBuffer_EmptyArray() {
        Converter converter = createUtf8Converter();

        byte[] empty = new byte[0];
        CharBuffer charBuffer = ByteArrayConversions.toCharBuffer(empty, converter);

        assertNotNull(charBuffer);
        assertEquals(0, charBuffer.length());
        assertEquals("", charBuffer.toString());
    }

    @Test
    public void testToCharBuffer_WithContent() {
        Converter converter = createUtf8Converter();

        String text = "JUnit4";
        byte[] bytes = text.getBytes(StandardCharsets.UTF_8);
        CharBuffer charBuffer = ByteArrayConversions.toCharBuffer(bytes, converter);

        assertNotNull(charBuffer);
        assertEquals(text.length(), charBuffer.length());
        assertEquals(text, charBuffer.toString());
    }

    @Test
    public void testToCharArray_ConsistencyWithString() {
        Converter converter = createUtf8Converter();

        String sample = "abcXYZ123";
        byte[] bytes = sample.getBytes(StandardCharsets.UTF_8);
        char[] chars = ByteArrayConversions.toCharArray(bytes, converter);

        assertArrayEquals(sample.toCharArray(), chars);
    }

    @Test
    public void testToStringBuffer_BuildsCorrectContent() {
        Converter converter = createUtf8Converter();

        String payload = "StringBufferTest";
        byte[] bytes = payload.getBytes(StandardCharsets.UTF_8);
        StringBuffer sb = ByteArrayConversions.toStringBuffer(bytes, converter);

        assertNotNull(sb);
        assertEquals(payload, sb.toString());
        // Ensure mutability of StringBuffer works as expected
        sb.append("-extra");
        assertEquals(payload + "-extra", sb.toString());
    }

    @Test
    public void testToStringBuilder_BuildsCorrectContent() {
        Converter converter = createUtf8Converter();

        String payload = "StringBuilderTest";
        byte[] bytes = payload.getBytes(StandardCharsets.UTF_8);
        StringBuilder sb = ByteArrayConversions.toStringBuilder(bytes, converter);

        assertNotNull(sb);
        assertEquals(payload, sb.toString());
        // Verify StringBuilder mutability
        sb.insert(0, ">>");
        assertEquals(">>" + payload, sb.toString());
    }

    @Test
    public void testAllConversionsUseSameCharset() {
        // Build a converter with a non‑default charset (ISO‑8859‑1) to prove the charset is honoured.
        ConverterOptions options = new ConverterOptions();
        try {
            options.getClass()
                    .getMethod("setCharset", Charset.class)
                    .invoke(options, StandardCharsets.ISO_8859_1);
        } catch (Exception ignored) {
        }
        Converter converter = new Converter(options);

        // The string contains characters that differ between UTF‑8 and ISO‑8859‑1.
        String original = "café"; // 'é' is 0xE9 in ISO‑8859‑1
        byte[] isoBytes = original.getBytes(StandardCharsets.ISO_8859_1);

        // All conversion methods should interpret the bytes using ISO‑8859‑1.
        assertEquals(original, ByteArrayConversions.toString(isoBytes, converter));
        assertEquals(original, ByteArrayConversions.toCharBuffer(isoBytes, converter).toString());
        assertArrayEquals(original.toCharArray(), ByteArrayConversions.toCharArray(isoBytes, converter));
        assertEquals(original, ByteArrayConversions.toStringBuffer(isoBytes, converter).toString());
        assertEquals(original, ByteArrayConversions.toStringBuilder(isoBytes, converter).toString());
    }
}
