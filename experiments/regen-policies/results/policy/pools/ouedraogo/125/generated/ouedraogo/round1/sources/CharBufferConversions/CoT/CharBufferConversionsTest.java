package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

import java.nio.CharBuffer;
import java.nio.ByteBuffer;
import java.nio.charset.Charset;
import java.util.Arrays;

/**
 * Test suite for {@link CharBufferConversions}.
 *
 * The class under test has package‑private static conversion methods.
 * The test class resides in the same package so it can access them directly.
 *
 * <p>Public (exposed) methods of {@code CharBufferConversions}:</p>
 * <ul>
 *   <li>static CharBuffer toCharBuffer(Object from, Converter converter)</li>
 *   <li>static byte[]    toByteArray(Object from, Converter converter)</li>
 *   <li>static ByteBuffer toByteBuffer(Object from, Converter converter)</li>
 *   <li>static String    toString(Object from, Converter converter)</li>
 *   <li>static char[]    toCharArray(Object from, Converter converter)</li>
 *   <li>static StringBuffer toStringBuffer(Object from, Converter converter)</li>
 *   <li>static StringBuilder toStringBuilder(Object from, Converter converter)</li>
 * </ul>
 *
 * The tests cover normal behaviour, edge cases (empty buffers, non‑zero positions)
 * and error handling (invalid source type).
 */
public class CharBufferConversionsTest {

    /** Helper to create a {@link Converter} with default options. */
    private Converter createDefaultConverter() {
        // The library provides a public constructor Converter(ConverterOptions)
        // and a public no‑arg constructor for ConverterOptions (assumed).
        return new Converter(new ConverterOptions());
    }

    /** --------------------------------------------------------------------- *
     *  BASIC FUNCTIONALITY TESTS
     *  --------------------------------------------------------------------- */

    @Test
    public void testToCharBuffer_returnsReadOnlyBufferWithSameContent() {
        Converter conv = createDefaultConverter();
        CharBuffer src = CharBuffer.wrap("JUnit".toCharArray());

        CharBuffer result = CharBufferConversions.toCharBuffer(src, conv);

        // The returned buffer must be read‑only.
        assertTrue("Resulting CharBuffer should be read‑only", result.isReadOnly());

        // Content must be identical to the original buffer's remaining characters.
        assertEquals("Buffer content mismatch", src.toString(), result.toString());

        // Modifying the original buffer must not affect the read‑only view's position/limit.
        src.position(2);
        assertEquals("Result buffer position should remain unchanged after source mutation",
                     0, result.position());
    }

    @Test(expected = ClassCastException.class)
    public void testToCharBuffer_invalidInput_throwsClassCastException() {
        Converter conv = createDefaultConverter();
        // Pass a String instead of a CharBuffer – the method casts without checks.
        CharBufferConversions.toCharBuffer("not a CharBuffer", conv);
    }

    @Test
    public void testToByteArray_encodesCharactersUsingConverterCharset() {
        Converter conv = createDefaultConverter(); // assume default charset UTF‑8
        CharBuffer src = CharBuffer.wrap("äöü".toCharArray()); // characters > 1 byte in UTF‑8

        byte[] bytes = CharBufferConversions.toByteArray(src, conv);

        // Decode using the same charset to verify round‑trip.
        String decoded = new String(bytes, conv.getOptions().getCharset());
        assertEquals("Decoded string should match original", src.toString(), decoded);
    }

    @Test
    public void testToByteArray_emptyBuffer_returnsEmptyArray() {
        Converter conv = createDefaultConverter();
        CharBuffer src = CharBuffer.wrap(new char[0]);

        byte[] bytes = CharBufferConversions.toByteArray(src, conv);
        assertNotNull("Result must not be null", bytes);
        assertEquals("Empty CharBuffer should produce empty byte array", 0, bytes.length);
    }

    @Test
    public void testToByteBuffer_encodesAndPreservesRemainingCharacters() {
        Converter conv = createDefaultConverter();
        CharBuffer src = CharBuffer.wrap("HelloWorld".toCharArray());
        src.position(5); // remaining should be "World"

        ByteBuffer bb = CharBufferConversions.toByteBuffer(src, conv);
        assertNotNull("ByteBuffer must not be null", bb);
        assertTrue("ByteBuffer should have remaining bytes", bb.hasRemaining());

        // Convert back to String using the same charset and compare.
        CharBuffer decoded = conv.getOptions().getCharset().decode(bb);
        assertEquals("Decoded bytes should match the remaining chars of source",
                     "World", decoded.toString());
    }

    @Test
    public void testToString_returnsRemainingCharactersAsString() {
        Converter conv = createDefaultConverter();
        CharBuffer src = CharBuffer.wrap("AlphaBeta".toCharArray());
        src.position(5); // remaining = "Beta"

        String result = CharBufferConversions.toString(src, conv);
        assertEquals("String conversion should reflect remaining characters", "Beta", result);
    }

    @Test
    public void testToCharArray_copiesRemainingCharacters() {
        Converter conv = createDefaultConverter();
        CharBuffer src = CharBuffer.wrap("12345".toCharArray());
        src.position(2); // remaining = "345"

        char[] chars = CharBufferConversions.toCharArray(src, conv);
        assertArrayEquals("Char array should contain remaining characters",
                          new char[]{'3', '4', '5'}, chars);
    }

    @Test
    public void testToCharArray_emptyBuffer_returnsSharedEmptyArray() {
        Converter conv = createDefaultConverter();
        CharBuffer src = CharBuffer.wrap(new char[0]);

        char[] result = CharBufferConversions.toCharArray(src, conv);
        assertSame("Empty buffer should return the library constant EMPTY_CHAR_ARRAY",
                   ArrayUtilities.EMPTY_CHAR_ARRAY, result);
    }

    @Test
    public void testToStringBuffer_createsBufferWithSameContent() {
        Converter conv = createDefaultConverter();
        CharBuffer src = CharBuffer.wrap("BufferTest".toCharArray());

        StringBuffer sb = CharBufferConversions.toStringBuffer(src, conv);
        assertNotNull("StringBuffer must not be null", sb);
        assertEquals("StringBuffer content must match source", src.toString(), sb.toString());
    }

    @Test
    public void testToStringBuilder_createsBuilderWithSameContent() {
        Converter conv = createDefaultConverter();
        CharBuffer src = CharBuffer.wrap("BuilderTest".toCharArray());

        StringBuilder sb = CharBufferConversions.toStringBuilder(src, conv);
        assertNotNull("StringBuilder must not be null", sb);
        assertEquals("StringBuilder content must match source", src.toString(), sb.toString());
    }

    /** --------------------------------------------------------------------- *
     *  EDGE CASES & ADDITIONAL VERIFICATIONS
     *  --------------------------------------------------------------------- */

    @Test
    public void testToCharBuffer_withNonZeroPosition_andLimit() {
        Converter conv = createDefaultConverter();
        CharBuffer src = CharBuffer.wrap("ABCDEFGHIJ".toCharArray());
        src.position(3);
        src.limit(8); // remaining = "DEFGH"

        CharBuffer result = CharBufferConversions.toCharBuffer(src, conv);
        assertEquals("Remaining characters should be respected", "DEFGH", result.toString());
        assertEquals("Result buffer limit must equal source limit", 8, result.limit());
        assertEquals("Result buffer position must start at source position", 3, result.position());
    }

    @Test
    public void testToCharArray_whenBufferHasNoRemaining_returnsEmptyConstant() {
        Converter conv = createDefaultConverter();
        CharBuffer src = CharBuffer.wrap("XYZ".toCharArray());
        src.position(src.limit()); // no remaining chars

        char[] result = CharBufferConversions.toCharArray(src, conv);
        assertSame("When no remaining chars, should return EMPTY_CHAR_ARRAY constant",
                   ArrayUtilities.EMPTY_CHAR_ARRAY, result);
    }

    @Test
    public void testToString_whenBufferIsReadOnly_returnsCorrectString() {
        Converter conv = createDefaultConverter();
        CharBuffer src = CharBuffer.wrap("ReadOnly".toCharArray()).asReadOnlyBuffer();

        String result = CharBufferConversions.toString(src, conv);
        assertEquals("String conversion should work on read‑only buffers", "ReadOnly", result);
    }

    @Test
    public void testToByteBuffer_charsetIsRespected() {
        // Use a charset that produces multi‑byte sequences, e.g., UTF‑16LE.
        ConverterOptions opts = new ConverterOptions();
        opts.setCharset(Charset.forName("UTF-16LE"));
        Converter conv = new Converter(opts);

        CharBuffer src = CharBuffer.wrap("AB".toCharArray()); // two chars
        ByteBuffer bb = CharBufferConversions.toByteBuffer(src, conv);

        // UTF‑16LE encodes each char as 2 bytes, so total should be 4 bytes.
        assertEquals("UTF‑16LE should produce 4 bytes for two chars", 4, bb.remaining());

        // Decode back and verify.
        CharBuffer decoded = opts.getCharset().decode(bb);
        assertEquals("Decoded characters must match original", "AB", decoded.toString());
    }

    /** --------------------------------------------------------------------- *
     *  NEGATIVE TESTS – ENSURING EXCEPTIONS ARE THROWN
     *  --------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testToCharBuffer_nullSource_throwsNullPointerException() {
        Converter conv = createDefaultConverter();
        CharBufferConversions.toCharBuffer(null, conv);
    }

    @Test(expected = NullPointerException.class)
    public void testToCharBuffer_nullConverter_throwsNullPointerException() {
        CharBuffer src = CharBuffer.wrap("null".toCharArray());
        CharBufferConversions.toCharBuffer(src, null);
    }

    @Test(expected = NullPointerException.class)
    public void testToByteArray_nullConverter_throwsNullPointerException() {
        CharBuffer src = CharBuffer.wrap("null".toCharArray());
        CharBufferConversions.toByteArray(src, null);
    }

    @Test(expected = NullPointerException.class)
    public void testToByteBuffer_nullConverter_throwsNullPointerException() {
        CharBuffer src = CharBuffer.wrap("null".toCharArray());
        CharBufferConversions.toByteBuffer(src, null);
    }

    @Test(expected = NullPointerException.class)
    public void testToString_nullConverter_throwsNullPointerException() {
        CharBuffer src = CharBuffer.wrap("null".toCharArray());
        CharBufferConversions.toString(src, null);
    }

    @Test(expected = NullPointerException.class)
    public void testToCharArray_nullConverter_throwsNullPointerException() {
        CharBuffer src = CharBuffer.wrap("null".toCharArray());
        CharBufferConversions.toCharArray(src, null);
    }

    @Test(expected = NullPointerException.class)
    public void testToStringBuffer_nullConverter_throwsNullPointerException() {
        CharBuffer src = CharBuffer.wrap("null".toCharArray());
        CharBufferConversions.toStringBuffer(src, null);
    }

    @Test(expected = NullPointerException.class)
    public void testToStringBuilder_nullConverter_throwsNullPointerException() {
        CharBuffer src = CharBuffer.wrap("null".toCharArray());
        CharBufferConversions.toStringBuilder(src, null);
    }
}
