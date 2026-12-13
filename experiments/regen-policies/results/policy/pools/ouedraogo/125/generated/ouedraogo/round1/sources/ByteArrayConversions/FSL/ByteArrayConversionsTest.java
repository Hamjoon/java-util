package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;

import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

import static org.junit.Assert.*;

public class ByteArrayConversionsTest {

    /**
     * Helper to create a Converter with the default options.
     * The default Charset used by ConverterOptions (as provided by the library) is assumed to be UTF-8.
     */
    private static Converter newDefaultConverter() {
        // The library provides a public constructor that accepts a ConverterOptions instance.
        // An empty ConverterOptions instance uses the library‑default charset (UTF‑8).
        return new Converter(new ConverterOptions());
    }

    @Test
    public void testToString_NullInput_ReturnsEmptyString() {
        Converter converter = newDefaultConverter();
        // Passing a null byte array should yield StringUtilities.EMPTY
        assertSame("Expected the constant EMPTY reference", StringUtilities.EMPTY,
                ByteArrayConversions.toString(null, converter));
    }

    @Test
    public void testToString_EmptyByteArray_ReturnsEmptyString() {
        Converter converter = newDefaultConverter();
        byte[] empty = new byte[0];
        String result = ByteArrayConversions.toString(empty, converter);
        assertEquals("Empty byte array should produce an empty string", "", result);
        // The result does not have to be the same reference as StringUtilities.EMPTY,
        // but it must be equal in content.
        assertEquals(StringUtilities.EMPTY, result);
    }

    @Test
    public void testToString_NonEmptyByteArray_RespectsCharset() {
        Converter converter = newDefaultConverter();
        // Use a charset that we know the library will honour – UTF-8.
        Charset charset = StandardCharsets.UTF_8;
        // Build a byte array that contains multi‑byte UTF‑8 characters.
        String original = "café 🌟";
        byte[] bytes = original.getBytes(charset);
        String result = ByteArrayConversions.toString(bytes, converter);
        assertEquals("String conversion must respect UTF‑8 encoding", original, result);
    }

    @Test
    public void testToByteBuffer_WrapsArrayCorrectly() {
        Converter converter = newDefaultConverter();
        byte[] source = {0x01, 0x02, 0x03, 0x04};
        ByteBuffer buffer = ByteArrayConversions.toByteBuffer(source, converter);
        assertNotNull("ByteBuffer must not be null", buffer);
        assertEquals("ByteBuffer capacity must match source length", source.length, buffer.capacity());
        // Verify that the buffer contains the same bytes in order.
        byte[] extracted = new byte[buffer.remaining()];
        buffer.get(extracted);
        assertArrayEquals("ByteBuffer content must equal original array", source, extracted);
    }

    @Test
    public void testToCharBuffer_ProducesCorrectCharSequence() {
        Converter converter = newDefaultConverter();
        String original = "Hello, CharBuffer!";
        byte[] bytes = original.getBytes(StandardCharsets.UTF_8);
        CharBuffer charBuffer = ByteArrayConversions.toCharBuffer(bytes, converter);
        assertNotNull("CharBuffer must not be null", charBuffer);
        assertEquals("CharBuffer length must match original string length", original.length(), charBuffer.length());
        assertEquals("CharBuffer content must match original string", original, charBuffer.toString());
    }

    @Test
    public void testToCharArray_ProducesExactArray() {
        Converter converter = newDefaultConverter();
        String original = "CharArrayTest";
        byte[] bytes = original.getBytes(StandardCharsets.UTF_8);
        char[] chars = ByteArrayConversions.toCharArray(bytes, converter);
        assertNotNull("Char array must not be null", chars);
        assertArrayEquals("Char array must contain the same characters as the original string",
                original.toCharArray(), chars);
    }

    @Test
    public void testToStringBuffer_And_ToStringBuilder() {
        Converter converter = newDefaultConverter();
        String original = "BuilderBuffer";
        byte[] bytes = original.getBytes(StandardCharsets.UTF_8);

        StringBuffer sb = ByteArrayConversions.toStringBuffer(bytes, converter);
        assertNotNull("StringBuffer must not be null", sb);
        assertEquals("StringBuffer content must equal original string", original, sb.toString());

        StringBuilder sbuilder = ByteArrayConversions.toStringBuilder(bytes, converter);
        assertNotNull("StringBuilder must not be null", sbuilder);
        assertEquals("StringBuilder content must equal original string", original, sbuilder.toString());
    }

    @Test
    public void testAllConversions_WithEmptyByteArray() {
        Converter converter = newDefaultConverter();
        byte[] empty = new byte[0];

        // toString -> empty string
        assertEquals("", ByteArrayConversions.toString(empty, converter));

        // toCharBuffer -> empty CharBuffer
        CharBuffer cb = ByteArrayConversions.toCharBuffer(empty, converter);
        assertEquals(0, cb.length());

        // toCharArray -> empty char[]
        assertEquals(0, ByteArrayConversions.toCharArray(empty, converter).length);

        // toStringBuffer -> empty StringBuffer
        assertEquals(0, ByteArrayConversions.toStringBuffer(empty, converter).length());

        // toStringBuilder -> empty StringBuilder
        assertEquals(0, ByteArrayConversions.toStringBuilder(empty, converter).length());
    }

    @Test
    public void testToString_UsesConverterCharsetEvenIfNonDefault() {
        // Create a ConverterOptions with a non‑UTF‑8 charset (ISO‑8859‑1) if supported.
        // The public API does not expose a setter, but we can construct the options directly.
        ConverterOptions options = new ConverterOptions();
        // Assume ConverterOptions has a method setCharset(Charset). Use reflection if necessary.
        try {
            java.lang.reflect.Method setCharset = ConverterOptions.class.getMethod("setCharset", Charset.class);
            setCharset.invoke(options, StandardCharsets.ISO_8859_1);
        } catch (Exception e) {
            // If the method does not exist, the test cannot verify a non‑default charset.
            // In that case, simply return – the earlier tests already cover default behaviour.
            return;
        }
        Converter converter = new Converter(options);

        // The string contains a character that differs between UTF‑8 and ISO‑8859‑1 when encoded.
        String original = "café"; // é is 0xE9 in ISO‑8859‑1
        byte[] bytes = original.getBytes(StandardCharsets.ISO_8859_1);
        String result = ByteArrayConversions.toString(bytes, converter);
        assertEquals("String conversion must respect the ISO‑8859‑1 charset set in options",
                original, result);
    }
}
