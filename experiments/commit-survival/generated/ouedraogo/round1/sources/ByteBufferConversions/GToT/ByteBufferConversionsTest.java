package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.ArrayUtilities;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import org.junit.Test;
import static org.junit.Assert.*;

public class ByteBufferConversionsTest {

    /** Helper to create a default Converter that uses UTF‑8 charset. */
    private static Converter defaultConverter() {
        // ConverterOptions is assumed to have a no‑arg constructor that defaults to UTF‑8.
        // If a different constructor is required, adjust accordingly.
        return new Converter(new ConverterOptions());
    }

    /* ----------------------------------------------------------------------
     *  Extraction of public (package‑private static) methods from ByteBufferConversions
     *  ----------------------------------------------------------------------
     *
     *  static CharBuffer toCharBuffer(Object from, Converter converter)
     *  static ByteBuffer toByteBuffer(Object from, Converter converter)
     *  static byte[]     toByteArray(Object from, Converter converter)
     *  static String     toString(Object from, Converter converter)
     *  static char[]     toCharArray(Object from, Converter converter)
     *  static StringBuffer toStringBuffer(Object from, Converter converter)
     *  static StringBuilder toStringBuilder(Object from, Converter converter)
     *
     *  All methods are package‑private static; they are therefore accessible from
     *  tests placed in the same package (com.cedarsoftware.util.convert).
     * ---------------------------------------------------------------------- */

    /** Basic test for toByteBuffer – verifies that a read‑only buffer is returned
     *  and that the original buffer’s position/limit are untouched. */
    @Test
    public void testToByteBuffer_ReadOnlyAndPositionPreserved() {
        Converter converter = defaultConverter();

        ByteBuffer original = ByteBuffer.allocate(10);
        original.put(new byte[]{1, 2, 3, 4});
        original.flip();                     // limit = 4, position = 0
        int originalPos = original.position();
        int originalLimit = original.limit();

        ByteBuffer result = ByteBufferConversions.toByteBuffer(original, converter);

        assertTrue("Resulting buffer must be read‑only", result.isReadOnly());
        assertEquals("Position must be preserved", originalPos, result.position());
        assertEquals("Limit must be preserved", originalLimit, result.limit());
        assertEquals("Remaining bytes must match", original.remaining(), result.remaining());
    }

    /** Basic functionality test for toByteArray – normal non‑empty buffer. */
    @Test
    public void testToByteArray_NonEmpty() {
        Converter converter = defaultConverter();

        byte[] source = {5, 6, 7, 8};
        ByteBuffer buffer = ByteBuffer.wrap(source);

        byte[] result = ByteBufferConversions.toByteArray(buffer, converter);
        assertArrayEquals("Byte array conversion should preserve content", source, result);
    }

    /** Edge case: empty buffer should return the shared EMPTY_BYTE_ARRAY constant. */
    @Test
    public void testToByteArray_EmptyBuffer() {
        Converter converter = defaultConverter();

        ByteBuffer empty = ByteBuffer.allocate(0);
        byte[] result = ByteBufferConversions.toByteArray(empty, converter);

        assertSame("Empty buffer must return the library constant EMPTY_BYTE_ARRAY",
                ArrayUtilities.EMPTY_BYTE_ARRAY, result);
    }

    /** Edge case: null input – the implementation casts directly to ByteBuffer,
     *  so a NullPointerException is expected. */
    @Test(expected = NullPointerException.class)
    public void testToByteArray_NullInput() {
        Converter converter = defaultConverter();
        ByteBufferConversions.toByteArray(null, converter);
    }

    /** Verify that toString correctly decodes UTF‑8 characters. */
    @Test
    public void testToString_SimpleAscii() {
        Converter converter = defaultConverter();

        String expected = "Hello, World!";
        ByteBuffer buffer = ByteBuffer.wrap(expected.getBytes(StandardCharsets.UTF_8));

        String actual = ByteBufferConversions.toString(buffer, converter);
        assertEquals("String conversion must match original text", expected, actual);
    }

    /** Verify that toString correctly handles multibyte UTF‑8 characters. */
    @Test
    public void testToString_MultibyteCharacters() {
        Converter converter = defaultConverter();

        String expected = "Café Δπ";               // contains 'é' (2 bytes) and Greek letters (2 bytes each)
        ByteBuffer buffer = ByteBuffer.wrap(expected.getBytes(StandardCharsets.UTF_8));

        String actual = ByteBufferConversions.toString(buffer, converter);
        assertEquals("Multibyte characters must be decoded correctly", expected, actual);
    }

    /** Basic test for toCharArray – should produce the same characters as the CharBuffer. */
    @Test
    public void testToCharArray_Basic() {
        Converter converter = defaultConverter();

        String source = "abcXYZ";
        ByteBuffer buffer = ByteBuffer.wrap(source.getBytes(StandardCharsets.UTF_8));

        char[] result = ByteBufferConversions.toCharArray(buffer, converter);
        assertArrayEquals("Char array must contain the same characters as the source string",
                source.toCharArray(), result);
    }

    /** Edge case for toCharArray when the buffer has a non‑zero position (only remaining bytes are converted). */
    @Test
    public void testToCharArray_WithOffset() {
        Converter converter = defaultConverter();

        byte[] full = "prefix123".getBytes(StandardCharsets.UTF_8);
        ByteBuffer buffer = ByteBuffer.wrap(full);
        // Move position to skip the "prefix"
        buffer.position(6);
        String expected = "123";

        char[] result = ByteBufferConversions.toCharArray(buffer, converter);
        assertArrayEquals("Only the remaining bytes after the current position should be converted",
                expected.toCharArray(), result);
    }

    /** Verify that toStringBuffer returns a StringBuffer containing the expected text. */
    @Test
    public void testToStringBuffer_Basic() {
        Converter converter = defaultConverter();

        String expected = "buffered text";
        ByteBuffer buffer = ByteBuffer.wrap(expected.getBytes(StandardCharsets.UTF_8));

        StringBuffer sb = ByteBufferConversions.toStringBuffer(buffer, converter);
        assertEquals("StringBuffer content must match source", expected, sb.toString());
    }

    /** Verify that toStringBuilder returns a StringBuilder containing the expected text. */
    @Test
    public void testToStringBuilder_Basic() {
        Converter converter = defaultConverter();

        String expected = "builder text";
        ByteBuffer buffer = ByteBuffer.wrap(expected.getBytes(StandardCharsets.UTF_8));

        StringBuilder sb = ByteBufferConversions.toStringBuilder(buffer, converter);
        assertEquals("StringBuilder content must match source", expected, sb.toString());
    }

    /** Direct test of toCharBuffer – ensures the returned CharBuffer has the correct remaining characters. */
    @Test
    public void testToCharBuffer_Direct() {
        Converter converter = defaultConverter();

        String text = "DirectCharBuffer";
        ByteBuffer buffer = ByteBuffer.wrap(text.getBytes(StandardCharsets.UTF_8));

        CharBuffer charBuffer = ByteBufferConversions.toCharBuffer(buffer, converter);
        assertEquals("CharBuffer length must equal source string length", text.length(), charBuffer.remaining());
        assertEquals("Content of CharBuffer must match source string", text, charBuffer.toString());
    }

    /** Edge case: passing a read‑only ByteBuffer with a non‑zero position to toByteArray. */
    @Test
    public void testToByteArray_ReadOnlyWithOffset() {
        Converter converter = defaultConverter();

        byte[] data = "offsetData".getBytes(StandardCharsets.UTF_8);
        ByteBuffer mutable = ByteBuffer.wrap(data);
        mutable.position(6);                     // skip "offset"
        ByteBuffer readOnly = mutable.asReadOnlyBuffer(); // now read‑only, position = 6

        byte[] expected = "Data".getBytes(StandardCharsets.UTF_8);
        byte[] result = ByteBufferConversions.toByteArray(readOnly, converter);
        assertArrayEquals("toByteArray must respect the buffer's current position", expected, result);
    }
}
