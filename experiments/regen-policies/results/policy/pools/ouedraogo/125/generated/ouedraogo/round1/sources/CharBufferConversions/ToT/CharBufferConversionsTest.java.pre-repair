package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.ArrayUtilities;
import com.cedarsoftware.util.convert.CharBufferConversions;
import org.junit.Test;

import java.nio.CharBuffer;
import java.nio.ByteBuffer;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class CharBufferConversionsTest {

    /** Helper to create a Converter that uses the supplied charset. */
    private static Converter converterWithCharset(Charset charset) {
        // The real ConverterOptions API is not shown; we assume it has a constructor
        // that accepts a Charset and a getter for that charset.
        ConverterOptions options = new ConverterOptions(charset);
        return new Converter(options);
    }

    /** --------------------------------------------------------------------- *
     *  toCharBuffer
     *  --------------------------------------------------------------------- */
    @Test
    public void testToCharBufferCreatesReadOnlyBuffer() {
        CharBuffer original = CharBuffer.wrap("Hello World");
        // move position to simulate a non‑zero position
        original.position(2);
        original.limit(8); // "llo Wo"

        Converter conv = converterWithCharset(StandardCharsets.UTF_8);
        CharBuffer result = CharBufferConversions.toCharBuffer(original, conv);

        // The result must be a read‑only view
        assertTrue("Resulting CharBuffer should be read‑only", result.isReadOnly());

        // Position and limit must be identical to the original buffer's values
        assertEquals("Position should be preserved", original.position(), result.position());
        assertEquals("Limit should be preserved", original.limit(),   result.limit());

        // Content must match the slice defined by position/limit
        char[] expected = new char[original.remaining()];
        original.get(expected);
        original.rewind(); // reset for further assertions
        char[] actual = new char[result.remaining()];
        result.get(actual);
        assertArrayEquals("Content of read‑only buffer must match original slice", expected, actual);
    }

    @Test(expected = ClassCastException.class)
    public void testToCharBufferFailsWhenNotACharBuffer() {
        // Passing a plain String should trigger a ClassCastException
        Converter conv = converterWithCharset(StandardCharsets.UTF_8);
        CharBufferConversions.toCharBuffer("Not a CharBuffer", conv);
    }

    /** --------------------------------------------------------------------- *
     *  toByteBuffer
     *  --------------------------------------------------------------------- */
    @Test
    public void testToByteBufferUsesConverterCharset() {
        CharBuffer source = CharBuffer.wrap("ß"); // a character that differs in UTF‑8 vs UTF‑16
        Converter conv = converterWithCharset(StandardCharsets.UTF_8);
        ByteBuffer bbUtf8 = CharBufferConversions.toByteBuffer(source, conv);
        byte[] utf8Bytes = new byte[bbUtf8.remaining()];
        bbUtf8.get(utf8Bytes);
        assertArrayEquals("UTF‑8 encoding expected", "ß".getBytes(StandardCharsets.UTF_8), utf8Bytes);

        // repeat with UTF‑16LE
        conv = converterWithCharset(StandardCharsets.UTF_16LE);
        ByteBuffer bbUtf16 = CharBufferConversions.toByteBuffer(source, conv);
        byte[] utf16Bytes = new byte[bbUtf16.remaining()];
        bbUtf16.get(utf16Bytes);
        assertArrayEquals("UTF‑16LE encoding expected", "ß".getBytes(StandardCharsets.UTF_16LE), utf16Bytes);
    }

    /** --------------------------------------------------------------------- *
     *  toByteArray
     *  --------------------------------------------------------------------- */
    @Test
    public void testToByteArrayMatchesEncodedBytes() {
        CharBuffer source = CharBuffer.wrap("Test ☃");
        Converter conv = converterWithCharset(StandardCharsets.UTF_8);
        byte[] result = CharBufferConversions.toByteArray(source, conv);
        assertArrayEquals("Byte array must equal UTF‑8 bytes of the source string",
                source.toString().getBytes(StandardCharsets.UTF_8), result);
    }

    /** --------------------------------------------------------------------- *
     *  toString
     *  --------------------------------------------------------------------- */
    @Test
    public void testToStringReturnsExactContent() {
        CharBuffer source = CharBuffer.wrap("Exact String");
        Converter conv = converterWithCharset(StandardCharsets.UTF_8);
        String result = CharBufferConversions.toString(source, conv);
        assertEquals("String conversion must be identical", source.toString(), result);
    }

    /** --------------------------------------------------------------------- *
     *  toCharArray
     *  --------------------------------------------------------------------- */
    @Test
    public void testToCharArrayNonEmptyBuffer() {
        CharBuffer source = CharBuffer.wrap("abcde");
        // slice the buffer to test remaining() handling
        source.position(1);
        source.limit(4); // "bcd"
        Converter conv = converterWithCharset(StandardCharsets.UTF_8);
        char[] result = CharBufferConversions.toCharArray(source, conv);
        assertArrayEquals("Char array must contain the remaining characters",
                new char[]{'b', 'c', 'd'}, result);
    }

    @Test
    public void testToCharArrayEmptyBufferReturnsSharedConstant() {
        CharBuffer empty = CharBuffer.allocate(0); // a buffer with no remaining chars
        Converter conv = converterWithCharset(StandardCharsets.UTF_8);
        char[] result = CharBufferConversions.toCharArray(empty, conv);
        assertSame("Empty char array must be the shared constant",
                ArrayUtilities.EMPTY_CHAR_ARRAY, result);
    }

    /** --------------------------------------------------------------------- *
     *  toStringBuffer
     *  --------------------------------------------------------------------- */
    @Test
    public void testToStringBufferCreatesEquivalentBuffer() {
        CharBuffer source = CharBuffer.wrap("StringBuffer test");
        Converter conv = converterWithCharset(StandardCharsets.UTF_8);
        StringBuffer sb = CharBufferConversions.toStringBuffer(source, conv);
        assertEquals("StringBuffer content must match source", source.toString(), sb.toString());
    }

    /** --------------------------------------------------------------------- *
     *  toStringBuilder
     *  --------------------------------------------------------------------- */
    @Test
    public void testToStringBuilderCreatesEquivalentBuilder() {
        CharBuffer source = CharBuffer.wrap("StringBuilder test");
        Converter conv = converterWithCharset(StandardCharsets.UTF_8);
        StringBuilder sb = CharBufferConversions.toStringBuilder(source, conv);
        assertEquals("StringBuilder content must match source", source.toString(), sb.toString());
    }
}
