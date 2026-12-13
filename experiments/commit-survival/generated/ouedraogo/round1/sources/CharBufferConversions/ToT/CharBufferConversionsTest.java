package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.ReadOnlyBufferException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

import static org.junit.Assert.*;

public class CharBufferConversionsTest {

    /** Helper to create a Converter that uses UTF‑8 charset */
    private static Converter utf8Converter() {
        ConverterOptions options = new ConverterOptions();
        // The real ConverterOptions class provides a setter for the charset.
        // If the API differs, adjust accordingly.
        options.setCharset(StandardCharsets.UTF_8);
        return new Converter(options);
    }

    /** Helper to create a read‑write CharBuffer from a String */
    private static CharBuffer writableCharBuffer(String s) {
        CharBuffer buf = CharBuffer.allocate(s.length());
        buf.put(s);
        buf.flip(); // prepare for reading
        return buf;
    }

    @Test
    public void testToCharBuffer_ReturnsReadOnlyCopy() {
        String text = "Hello CharBuffer!";
        CharBuffer original = writableCharBuffer(text);
        Converter conv = utf8Converter();

        CharBuffer result = CharBufferConversions.toCharBuffer(original, conv);

        // The result must be a read‑only buffer
        assertTrue("Result should be read‑only", result.isReadOnly());

        // Content must be identical
        assertEquals("Content must match original", original.toString(), result.toString());

        // Modifying the original buffer's position must not affect the result buffer
        original.position(original.limit()); // move to end
        assertEquals("Result position should stay at 0", 0, result.position());

        // Ensure result cannot be written to
        try {
            result.put('X');
            fail("Expected ReadOnlyBufferException when writing to read‑only buffer");
        } catch (ReadOnlyBufferException ignored) {
        }
    }

    @Test
    public void testToCharBuffer_NullOrWrongType() {
        Converter conv = utf8Converter();

        // Null argument – should throw NullPointerException from the cast
        try {
            CharBufferConversions.toCharBuffer(null, conv);
            fail("Expected NullPointerException for null input");
        } catch (NullPointerException ignored) {
        }

        // Wrong type – should throw ClassCastException
        try {
            CharBufferConversions.toCharBuffer("not a CharBuffer", conv);
            fail("Expected ClassCastException for non‑CharBuffer input");
        } catch (ClassCastException ignored) {
        }
    }

    @Test
    public void testToByteBuffer_EncodingMatchesCharset() {
        String text = "πρόγραμμα"; // contains non‑ASCII characters
        CharBuffer src = writableCharBuffer(text);
        Converter conv = utf8Converter();

        ByteBuffer bb = CharBufferConversions.toByteBuffer(src, conv);

        // Expected bytes using the same charset directly
        ByteBuffer expected = StandardCharsets.UTF_8.encode(writableCharBuffer(text));

        // Compare remaining bytes
        assertEquals("ByteBuffer remaining length", expected.remaining(), bb.remaining());
        byte[] actualBytes = new byte[bb.remaining()];
        bb.get(actualBytes);
        byte[] expectedBytes = new byte[expected.remaining()];
        expected.get(expectedBytes);
        assertArrayEquals("Encoded bytes must match UTF‑8 encoding", expectedBytes, actualBytes);
    }

    @Test
    public void testToByteArray_DelegatesToByteBufferConversions() {
        String text = "ByteArrayTest";
        CharBuffer src = writableCharBuffer(text);
        Converter conv = utf8Converter();

        byte[] result = CharBufferConversions.toByteArray(src, conv);

        // Expected using charset directly
        byte[] expected = StandardCharsets.UTF_8.encode(writableCharBuffer(text)).array();

        // ByteBuffer may have a backing array larger than needed; compare only the used portion
        int length = StandardCharsets.UTF_8.encode(writableCharBuffer(text)).remaining();
        assertArrayEquals("Byte array must match UTF‑8 encoded bytes",
                Arrays.copyOf(expected, length), result);
    }

    @Test
    public void testToString_UsesUnderlyingCharBuffer() {
        String text = "String conversion test";
        CharBuffer src = writableCharBuffer(text);
        Converter conv = utf8Converter();

        String result = CharBufferConversions.toString(src, conv);
        assertEquals("toString should return the original string", text, result);
    }

    @Test
    public void testToCharArray_NonEmptyAndEmptyBuffers() {
        // Non‑empty case
        String text = "CharArray";
        CharBuffer src = writableCharBuffer(text);
        Converter conv = utf8Converter();

        char[] chars = CharBufferConversions.toCharArray(src, conv);
        assertArrayEquals("Char array must contain same characters as source",
                text.toCharArray(), chars);

        // Empty case – use a zero‑length CharBuffer
        CharBuffer empty = CharBuffer.allocate(0);
        char[] emptyResult = CharBufferConversions.toCharArray(empty, conv);
        assertSame("Empty char array must be the shared EMPTY_CHAR_ARRAY constant",
                com.cedarsoftware.util.ArrayUtilities.EMPTY_CHAR_ARRAY, emptyResult);
    }

    @Test
    public void testToStringBuffer_And_ToStringBuilder() {
        String text = "BuilderTest";
        CharBuffer src = writableCharBuffer(text);
        Converter conv = utf8Converter();

        StringBuffer sb = CharBufferConversions.toStringBuffer(src, conv);
        assertEquals("StringBuffer content must match source", text, sb.toString());

        StringBuilder sbld = CharBufferConversions.toStringBuilder(src, conv);
        assertEquals("StringBuilder content must match source", text, sbld.toString());
    }

    @Test
    public void testAllMethodsWithReadOnlyCharBufferInput() {
        // Build a read‑only CharBuffer directly
        CharBuffer readOnly = writableCharBuffer("ReadOnly").asReadOnlyBuffer();
        Converter conv = utf8Converter();

        // toCharBuffer should return the same read‑only instance (or another read‑only copy)
        CharBuffer result = CharBufferConversions.toCharBuffer(readOnly, conv);
        assertTrue("Result must still be read‑only", result.isReadOnly());
        assertEquals("Content must be preserved", "ReadOnly", result.toString());

        // Verify that subsequent conversions still work
        assertEquals("String conversion", "ReadOnly", CharBufferConversions.toString(readOnly, conv));
        assertArrayEquals("Char array conversion",
                "ReadOnly".toCharArray(),
                CharBufferConversions.toCharArray(readOnly, conv));
    }
}
