package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.ArrayUtilities;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import org.junit.Test;
import static org.junit.Assert.*;

public class CharBufferConversionsTest {

    /** Helper to create a Converter with the default options (UTF‑8 charset). */
    private static Converter createConverter() {
        // The library supplies a public constructor that accepts ConverterOptions.
        // The default constructor of ConverterOptions uses UTF‑8 as the charset.
        ConverterOptions options = new ConverterOptions();
        return new Converter(options);
    }

    /* --------------------------------------------------------------------- *
     *  Tests for toCharBuffer(Object, Converter)
     * --------------------------------------------------------------------- */

    @Test
    public void testToCharBuffer_Basic() {
        CharBuffer original = CharBuffer.wrap("hello world");
        // keep a copy of the original state
        int originalPos = original.position();
        int originalLim = original.limit();

        CharBuffer result = CharBufferConversions.toCharBuffer(original, createConverter());

        // result must be a read‑only view
        assertTrue("Resulting CharBuffer should be read‑only", result.isReadOnly());

        // content must be identical
        assertEquals("Content must match original", original.toString(), result.toString());

        // original buffer must not have been altered (position/limit unchanged)
        assertEquals("Original position unchanged", originalPos, original.position());
        assertEquals("Original limit unchanged", originalLim, original.limit());
    }

    @Test(expected = ClassCastException.class)
    public void testToCharBuffer_WrongType() {
        // Passing a String (or any non‑CharBuffer) should cause a ClassCastException
        CharBufferConversions.toCharBuffer("not a CharBuffer", createConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToCharBuffer_NullInput() {
        CharBufferConversions.toCharBuffer(null, createConverter());
    }

    /* --------------------------------------------------------------------- *
     *  Tests for toByteArray(Object, Converter)
     * --------------------------------------------------------------------- */

    @Test
    public void testToByteArray_Basic() {
        CharBuffer src = CharBuffer.wrap("ABC");
        byte[] expected = "ABC".getBytes(StandardCharsets.UTF_8);
        byte[] actual = CharBufferConversions.toByteArray(src, createConverter());
        assertArrayEquals("Byte array must represent the UTF‑8 encoding of the chars", expected, actual);
    }

    @Test
    public void testToByteArray_EmptyBuffer() {
        CharBuffer src = CharBuffer.wrap("");
        byte[] actual = CharBufferConversions.toByteArray(src, createConverter());
        assertEquals("Empty CharBuffer should produce an empty byte array", 0, actual.length);
    }

    /* --------------------------------------------------------------------- *
     *  Tests for toByteBuffer(Object, Converter)
     * --------------------------------------------------------------------- */

    @Test
    public void testToByteBuffer_Basic() {
        CharBuffer src = CharBuffer.wrap("xyz");
        ByteBuffer bb = CharBufferConversions.toByteBuffer(src, createConverter());

        // The ByteBuffer should be ready for reading (position = 0)
        assertEquals("ByteBuffer position should be 0 after encode", 0, bb.position());

        // Verify content
        byte[] expected = "xyz".getBytes(StandardCharsets.UTF_8);
        byte[] actual = new byte[bb.remaining()];
        bb.get(actual);
        assertArrayEquals("Encoded bytes must match UTF‑8 representation", expected, actual);
    }

    @Test
    public void testToByteBuffer_Empty() {
        CharBuffer src = CharBuffer.wrap("");
        ByteBuffer bb = CharBufferConversions.toByteBuffer(src, createConverter());
        assertEquals("Empty CharBuffer should yield ByteBuffer with zero remaining", 0, bb.remaining());
    }

    /* --------------------------------------------------------------------- *
     *  Tests for toString(Object, Converter)
     * --------------------------------------------------------------------- */

    @Test
    public void testToString_Basic() {
        CharBuffer src = CharBuffer.wrap("sample text");
        String result = CharBufferConversions.toString(src, createConverter());
        assertEquals("String conversion must preserve characters", "sample text", result);
    }

    @Test
    public void testToString_Empty() {
        CharBuffer src = CharBuffer.wrap("");
        String result = CharBufferConversions.toString(src, createConverter());
        assertEquals("Empty CharBuffer must become empty String", "", result);
    }

    /* --------------------------------------------------------------------- *
     *  Tests for toCharArray(Object, Converter)
     * --------------------------------------------------------------------- */

    @Test
    public void testToCharArray_Basic() {
        CharBuffer src = CharBuffer.wrap("abcde");
        char[] expected = "abcde".toCharArray();
        char[] actual = CharBufferConversions.toCharArray(src, createConverter());
        assertArrayEquals("Char array must contain the same characters", expected, actual);
    }

    @Test
    public void testToCharArray_Empty() {
        CharBuffer src = CharBuffer.wrap("");
        char[] actual = CharBufferConversions.toCharArray(src, createConverter());
        // The class returns a shared constant for empty arrays; we compare length and reference.
        assertSame("Empty CharBuffer should return the shared EMPTY_CHAR_ARRAY constant",
                ArrayUtilities.EMPTY_CHAR_ARRAY, actual);
    }

    /* --------------------------------------------------------------------- *
     *  Tests for toStringBuffer(Object, Converter)
     * --------------------------------------------------------------------- */

    @Test
    public void testToStringBuffer_Basic() {
        CharBuffer src = CharBuffer.wrap("buffer test");
        StringBuffer sb = CharBufferConversions.toStringBuffer(src, createConverter());
        assertEquals("StringBuffer content must match source", "buffer test", sb.toString());
    }

    @Test
    public void testToStringBuffer_Empty() {
        CharBuffer src = CharBuffer.wrap("");
        StringBuffer sb = CharBufferConversions.toStringBuffer(src, createConverter());
        assertEquals("Empty source must give empty StringBuffer", "", sb.toString());
    }

    /* --------------------------------------------------------------------- *
     *  Tests for toStringBuilder(Object, Converter)
     * --------------------------------------------------------------------- */

    @Test
    public void testToStringBuilder_Basic() {
        CharBuffer src = CharBuffer.wrap("builder test");
        StringBuilder sb = CharBufferConversions.toStringBuilder(src, createConverter());
        assertEquals("StringBuilder content must match source", "builder test", sb.toString());
    }

    @Test
    public void testToStringBuilder_Empty() {
        CharBuffer src = CharBuffer.wrap("");
        StringBuilder sb = CharBufferConversions.toStringBuilder(src, createConverter());
        assertEquals("Empty source must give empty StringBuilder", "", sb.toString());
    }

    /* --------------------------------------------------------------------- *
     *  Additional sanity checks – ensure that none of the conversion methods
     *  modify the original CharBuffer's state.
     * --------------------------------------------------------------------- */

    @Test
    public void testMethods_DoNotAlterOriginalBufferState() {
        CharBuffer original = CharBuffer.wrap("stateful");
        int pos = original.position();
        int lim = original.limit();

        // invoke each conversion method
        CharBufferConversions.toCharBuffer(original, createConverter());
        CharBufferConversions.toByteArray(original, createConverter());
        CharBufferConversions.toByteBuffer(original, createConverter());
        CharBufferConversions.toString(original, createConverter());
        CharBufferConversions.toCharArray(original, createConverter());
        CharBufferConversions.toStringBuffer(original, createConverter());
        CharBufferConversions.toStringBuilder(original, createConverter());

        // verify original state unchanged
        assertEquals("Position unchanged after all conversions", pos, original.position());
        assertEquals("Limit unchanged after all conversions", lim, original.limit());
    }
}
