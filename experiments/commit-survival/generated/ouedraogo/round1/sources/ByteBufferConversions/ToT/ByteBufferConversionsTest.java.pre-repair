package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.ArrayUtilities;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.Charset;
import org.junit.Test;

import static org.junit.Assert.*;

public class ByteBufferConversionsTest {

    /** Helper to create a Converter with the default options (UTF‑8 charset). */
    private static Converter defaultConverter() {
        // The Converter API does not expose a way to set the charset directly,
        // but the default ConverterOptions uses UTF‑8.  Creating a plain
        // Converter instance is sufficient for the tests.
        return new Converter(new ConverterOptions());
    }

    @Test
    public void testToByteBufferCreatesReadOnlyCopy() {
        ByteBuffer original = ByteBuffer.allocate(10);
        original.put(new byte[]{1, 2, 3, 4, 5});
        original.position(2);           // change position to a non‑zero value
        original.limit(8);              // set a custom limit

        Converter converter = defaultConverter();

        ByteBuffer result = ByteBufferConversions.toByteBuffer(original, converter);

        // The result must be a read‑only buffer
        assertTrue("Resulting buffer should be read‑only", result.isReadOnly());

        // The content must be identical
        assertEquals("Capacity should be equal", original.capacity(), result.capacity());
        assertEquals("Limit should be equal to original limit", original.limit(), result.limit());

        // Position of the returned buffer must start at 0 (asReadOnlyBuffer creates a fresh view)
        assertEquals("Resulting buffer position should be 0", 0, result.position());

        // Modifying the position of the original must NOT affect the read‑only copy
        original.position(5);
        assertEquals("Resulting buffer position should stay 0 after original changes", 0, result.position());
    }

    @Test(expected = ClassCastException.class)
    public void testToByteBufferRejectsNonByteBuffer() {
        Converter converter = defaultConverter();
        // Passing a String should cause a ClassCastException inside toByteBuffer
        ByteBufferConversions.toByteBuffer("not a buffer", converter);
    }

    @Test
    public void testToByteArrayTypical() {
        byte[] data = new byte[]{10, 20, 30, 40};
        ByteBuffer buffer = ByteBuffer.wrap(data);
        Converter converter = defaultConverter();

        byte[] result = ByteBufferConversions.toByteArray(buffer, converter);
        assertArrayEquals("Byte array should match the buffer contents", data, result);
    }

    @Test
    public void testToByteArrayEmptyBufferReturnsConstant() {
        ByteBuffer empty = ByteBuffer.allocate(0);
        Converter converter = defaultConverter();

        byte[] result = ByteBufferConversions.toByteArray(empty, converter);
        assertSame("Empty buffer should return the shared EMPTY_BYTE_ARRAY constant",
                ArrayUtilities.EMPTY_BYTE_ARRAY, result);
    }

    @Test
    public void testToCharBufferDecodesUtf8Correctly() {
        // "Hello €" encoded in UTF‑8 (Euro sign is three bytes: 0xE2 0x82 0xAC)
        byte[] utf8Bytes = "Hello €".getBytes(Charset.forName("UTF-8"));
        ByteBuffer buffer = ByteBuffer.wrap(utf8Bytes);
        Converter converter = defaultConverter();

        CharBuffer charBuffer = ByteBufferConversions.toCharBuffer(buffer, converter);
        assertEquals("CharBuffer length should match string length", "Hello €".length(), charBuffer.length());
        assertEquals("Decoded characters must match original string", "Hello €", charBuffer.toString());
    }

    @Test
    public void testToStringUsesCharBufferToString() {
        String original = "JUnit Test";
        ByteBuffer buffer = ByteBuffer.wrap(original.getBytes(Charset.forName("UTF-8")));
        Converter converter = defaultConverter();

        String result = ByteBufferConversions.toString(buffer, converter);
        assertEquals("String conversion must produce the original string", original, result);
    }

    @Test
    public void testToCharArrayMatchesCharBuffer() {
        String text = "CharArray";
        ByteBuffer buffer = ByteBuffer.wrap(text.getBytes(Charset.forName("UTF-8")));
        Converter converter = defaultConverter();

        char[] result = ByteBufferConversions.toCharArray(buffer, converter);
        assertArrayEquals("Char array should equal the characters of the original string",
                text.toCharArray(), result);
    }

    @Test
    public void testToStringBufferCreatesCorrectContent() {
        String text = "StringBuffer";
        ByteBuffer buffer = ByteBuffer.wrap(text.getBytes(Charset.forName("UTF-8")));
        Converter converter = defaultConverter();

        StringBuffer sb = ByteBufferConversions.toStringBuffer(buffer, converter);
        assertEquals("StringBuffer content must match original text", text, sb.toString());
    }

    @Test
    public void testToStringBuilderCreatesCorrectContent() {
        String text = "StringBuilder";
        ByteBuffer buffer = ByteBuffer.wrap(text.getBytes(Charset.forName("UTF-8")));
        Converter converter = defaultConverter();

        StringBuilder sb = ByteBufferConversions.toStringBuilder(buffer, converter);
        assertEquals("StringBuilder content must match original text", text, sb.toString());
    }

    @Test
    public void testToByteArrayDoesNotAlterOriginalBufferPosition() {
        byte[] data = new byte[]{5, 6, 7, 8};
        ByteBuffer buffer = ByteBuffer.wrap(data);
        buffer.position(2); // set a non‑zero position
        Converter converter = defaultConverter();

        byte[] result = ByteBufferConversions.toByteArray(buffer, converter);

        // The original buffer's position must remain unchanged after conversion
        assertEquals("Original buffer position should stay unchanged", 2, buffer.position());

        // The returned array should contain only the remaining bytes (position 2 -> bytes 7,8)
        assertArrayEquals("Returned array should contain the remaining bytes only",
                new byte[]{7, 8}, result);
    }
}
