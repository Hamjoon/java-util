package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

import static com.cedarsoftware.util.ArrayUtilities.EMPTY_BYTE_ARRAY;
import static org.junit.Assert.*;

public class ByteBufferConversionsTest {

    /** Helper to create a Converter that uses UTF‑8 charset (the most common default). */
    private static Converter createUtf8Converter() {
        ConverterOptions options = new ConverterOptions();
        // The real ConverterOptions class provides a way to set the charset.
        // If a setter is not available we rely on the default which is UTF‑8 in most
        // Cedar implementations.  The test only needs a non‑null charset.
        options.setCharset(StandardCharsets.UTF_8);
        return new Converter(options);
    }

    // ----------------------------------------------------------------------
    // 1.  List of package‑private static methods (extracted from the source)
    // ----------------------------------------------------------------------
    // CharBuffer toCharBuffer(Object from, Converter converter)
    // ByteBuffer toByteBuffer(Object from, Converter converter)
    // byte[]     toByteArray(Object from, Converter converter)
    // String     toString(Object from, Converter converter)
    // char[]     toCharArray(Object from, Converter converter)
    // StringBuffer toStringBuffer(Object from, Converter converter)
    // StringBuilder toStringBuilder(Object from, Converter converter)

    // ----------------------------------------------------------------------
    // Basic functionality tests
    // ----------------------------------------------------------------------

    @Test
    public void testToByteBuffer_ReturnsReadOnlyCopy() {
        ByteBuffer original = ByteBuffer.allocate(10);
        original.put((byte) 1).put((byte) 2).flip(); // position = 0, limit = 2
        Converter converter = createUtf8Converter();

        ByteBuffer result = ByteBufferConversions.toByteBuffer(original, converter);

        // The result must be a different instance
        assertNotSame("Result should be a new buffer", original, result);
        // It must be read‑only
        assertTrue("Result must be read‑only", result.isReadOnly());
        // Content must be identical
        assertEquals("Remaining bytes must match", original.remaining(), result.remaining());
        for (int i = 0; i < original.remaining(); i++) {
            assertEquals(original.get(i), result.get(i));
        }

        // Original buffer's position must stay unchanged
        assertEquals("Original position must stay unchanged", 0, original.position());
    }

    @Test
    public void testToCharBuffer_DecodesUtf8Correctly() {
        String text = "Hello, 世界";
        byte[] bytes = text.getBytes(StandardCharsets.UTF_8);
        ByteBuffer buffer = ByteBuffer.wrap(bytes);
        Converter converter = createUtf8Converter();

        CharBuffer charBuffer = ByteBufferConversions.toCharBuffer(buffer, converter);
        assertEquals("Decoded string must match original", text, charBuffer.toString());
    }

    @Test
    public void testToByteArray_NonEmptyBuffer() {
        byte[] source = {10, 20, 30, 40};
        ByteBuffer buffer = ByteBuffer.wrap(source);
        Converter converter = createUtf8Converter();

        byte[] result = ByteBufferConversions.toByteArray(buffer, converter);

        assertArrayEquals("Byte array must contain the same bytes", source, result);
        // Ensure the original buffer's position is unchanged
        assertEquals("Original buffer position must be unchanged", 0, buffer.position());
    }

    @Test
    public void testToByteArray_EmptyBufferReturnsConstant() {
        ByteBuffer empty = ByteBuffer.allocate(0);
        Converter converter = createUtf8Converter();

        byte[] result = ByteBufferConversions.toByteArray(empty, converter);
        assertSame("Empty buffer should return the shared EMPTY_BYTE_ARRAY constant",
                EMPTY_BYTE_ARRAY, result);
    }

    @Test
    public void testToString_UsesCharBufferConversion() {
        String expected = "JUnit Test";
        ByteBuffer buffer = ByteBuffer.wrap(expected.getBytes(StandardCharsets.UTF_8));
        Converter converter = createUtf8Converter();

        String result = ByteBufferConversions.toString(buffer, converter);
        assertEquals("String conversion must match original", expected, result);
    }

    @Test
    public void testToCharArray_ReturnsCorrectArray() {
        String text = "CharArray";
        ByteBuffer buffer = ByteBuffer.wrap(text.getBytes(StandardCharsets.UTF_8));
        Converter converter = createUtf8Converter();

        char[] result = ByteBufferConversions.toCharArray(buffer, converter);
        assertArrayEquals("Char array must match original chars",
                text.toCharArray(), result);
    }

    @Test
    public void testToStringBuffer_ReturnsEquivalentContent() {
        String text = "StringBufferContent";
        ByteBuffer buffer = ByteBuffer.wrap(text.getBytes(StandardCharsets.UTF_8));
        Converter converter = createUtf8Converter();

        StringBuffer sb = ByteBufferConversions.toStringBuffer(buffer, converter);
        assertEquals("StringBuffer content must be identical", text, sb.toString());
    }

    @Test
    public void testToStringBuilder_ReturnsEquivalentContent() {
        String text = "StringBuilderContent";
        ByteBuffer buffer = ByteBuffer.wrap(text.getBytes(StandardCharsets.UTF_8));
        Converter converter = createUtf8Converter();

        StringBuilder sb = ByteBufferConversions.toStringBuilder(buffer, converter);
        assertEquals("StringBuilder content must be identical", text, sb.toString());
    }

    // ----------------------------------------------------------------------
    // Edge‑case and exception tests
    // ----------------------------------------------------------------------

    @Test(expected = NullPointerException.class)
    public void testToByteBuffer_NullInputThrowsNPE() {
        Converter converter = createUtf8Converter();
        ByteBufferConversions.toByteBuffer(null, converter);
    }

    @Test(expected = ClassCastException.class)
    public void testToByteBuffer_WrongObjectTypeThrowsCCE() {
        Converter converter = createUtf8Converter();
        // Passing a String instead of ByteBuffer triggers a cast failure
        ByteBufferConversions.toByteBuffer("not a ByteBuffer", converter);
    }

    @Test
    public void testToByteArray_NullBufferHandledGracefully() {
        // toByteArray internally calls toByteBuffer, which will NPE on null.
        // We verify that the method propagates the NPE rather than swallowing it.
        Converter converter = createUtf8Converter();
        try {
            ByteBufferConversions.toByteArray(null, converter);
            fail("Expected NullPointerException");
        } catch (NullPointerException ignored) {
            // expected
        }
    }

    @Test
    public void testToCharBuffer_EmptyByteBufferProducesEmptyCharBuffer() {
        ByteBuffer empty = ByteBuffer.allocate(0);
        Converter converter = createUtf8Converter();

        CharBuffer charBuffer = ByteBufferConversions.toCharBuffer(empty, converter);
        assertEquals("Empty input must produce empty CharBuffer", 0, charBuffer.remaining());
    }

    @Test
    public void testToString_EmptyBufferReturnsEmptyString() {
        ByteBuffer empty = ByteBuffer.allocate(0);
        Converter converter = createUtf8Converter();

        String result = ByteBufferConversions.toString(empty, converter);
        assertEquals("Empty buffer should result in empty string", "", result);
    }

    @Test
    public void testToCharArray_EmptyBufferReturnsEmptyArray() {
        ByteBuffer empty = ByteBuffer.allocate(0);
        Converter converter = createUtf8Converter();

        char[] result = ByteBufferConversions.toCharArray(empty, converter);
        assertEquals("Empty buffer should result in empty char array", 0, result.length);
    }

    @Test
    public void testToStringBuffer_EmptyBufferReturnsEmptyStringBuffer() {
        ByteBuffer empty = ByteBuffer.allocate(0);
        Converter converter = createUtf8Converter();

        StringBuffer sb = ByteBufferConversions.toStringBuffer(empty, converter);
        assertEquals("Empty buffer should give empty StringBuffer", 0, sb.length());
    }

    @Test
    public void testToStringBuilder_EmptyBufferReturnsEmptyStringBuilder() {
        ByteBuffer empty = ByteBuffer.allocate(0);
        Converter converter = createUtf8Converter();

        StringBuilder sb = ByteBufferConversions.toStringBuilder(empty, converter);
        assertEquals("Empty buffer should give empty StringBuilder", 0, sb.length());
    }
}
