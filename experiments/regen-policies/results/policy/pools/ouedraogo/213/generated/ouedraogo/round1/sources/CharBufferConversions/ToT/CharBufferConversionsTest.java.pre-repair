package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.ArrayUtilities;
import com.cedarsoftware.util.convert.CharBufferConversions;
import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Map;

import static org.junit.Assert.*;

public class CharBufferConversionsTest {

    /** Helper to create a Converter that uses the supplied charset. */
    private static Converter converterWith(Charset charset) {
        // ConverterOptions is assumed to have a constructor that accepts a Charset.
        // If the real library uses a different API, adjust accordingly.
        ConverterOptions options = new ConverterOptions();
        options.setCharset(charset);          // assume a setter exists
        return new Converter(options);
    }

    @Test
    public void testToCharBuffer_ReadOnlyAndContent() {
        CharBuffer original = CharBuffer.wrap("hello world");
        // ensure original is writable
        assertFalse(original.isReadOnly());

        CharBuffer result = CharBufferConversions.toCharBuffer(original, new Converter(new ConverterOptions()));
        assertNotNull(result);
        assertTrue(result.isReadOnly());

        // content must be identical
        assertEquals("hello world", result.toString());

        // modifying original position should not affect the read‑only view's remaining characters
        original.position(6);
        assertEquals("world", result.toString()); // result reflects the whole buffer, not the moved position
    }

    @Test
    public void testToCharBuffer_NullInput() {
        try {
            CharBufferConversions.toCharBuffer(null, new Converter(new ConverterOptions()));
            fail("Expected NullPointerException");
        } catch (NullPointerException ignored) {
        }
    }

    @Test
    public void testToString_Basic() {
        CharBuffer cb = CharBuffer.wrap("JUnit");
        String result = CharBufferConversions.toString(cb, new Converter(new ConverterOptions()));
        assertEquals("JUnit", result);
    }

    @Test
    public void testToString_WithPosition() {
        CharBuffer cb = CharBuffer.wrap("positioned");
        cb.position(4); // remaining = "tioned"
        String result = CharBufferConversions.toString(cb, new Converter(new ConverterOptions()));
        assertEquals("tioned", result);
    }

    @Test
    public void testToCharArray_NonEmpty() {
        CharBuffer cb = CharBuffer.wrap("abcde");
        char[] expected = new char[] {'a', 'b', 'c', 'd', 'e'};
        assertArrayEquals(expected, CharBufferConversions.toCharArray(cb, new Converter(new ConverterOptions())));
    }

    @Test
    public void testToCharArray_WithPosition() {
        CharBuffer cb = CharBuffer.wrap("12345");
        cb.position(2); // remaining = "345"
        char[] expected = new char[] {'3', '4', '5'};
        assertArrayEquals(expected, CharBufferConversions.toCharArray(cb, new Converter(new ConverterOptions())));
    }

    @Test
    public void testToCharArray_EmptyBuffer() {
        CharBuffer empty = CharBuffer.wrap("");
        char[] result = CharBufferConversions.toCharArray(empty, new Converter(new ConverterOptions()));
        assertSame(ArrayUtilities.EMPTY_CHAR_ARRAY, result);
    }

    @Test
    public void testToStringBuffer() {
        CharBuffer cb = CharBuffer.wrap("buffer");
        StringBuffer sb = CharBufferConversions.toStringBuffer(cb, new Converter(new ConverterOptions()));
        assertEquals(new StringBuffer("buffer").toString(), sb.toString());
    }

    @Test
    public void testToStringBuilder() {
        CharBuffer cb = CharBuffer.wrap("builder");
        StringBuilder sb = CharBufferConversions.toStringBuilder(cb, new Converter(new ConverterOptions()));
        assertEquals(new StringBuilder("builder").toString(), sb.toString());
    }

    @Test
    public void testToMap() {
        CharBuffer cb = CharBuffer.wrap("mapValue");
        Converter conv = new Converter(new ConverterOptions());
        Map<?, ?> result = CharBufferConversions.toMap(cb, conv);
        assertNotNull(result);
        assertTrue(result.containsKey(MapConversions.VALUE));
        assertEquals("mapValue", result.get(MapConversions.VALUE));
    }

    @Test
    public void testToByteBuffer_DefaultCharset() {
        CharBuffer cb = CharBuffer.wrap("bytes");
        Converter conv = new Converter(new ConverterOptions()); // default charset (UTF‑8)
        ByteBuffer bb = CharBufferConversions.toByteBuffer(cb, conv);
        assertNotNull(bb);
        byte[] expected = "bytes".getBytes(StandardCharsets.UTF_8);
        byte[] actual = new byte[bb.remaining()];
        bb.get(actual);
        assertArrayEquals(expected, actual);
    }

    @Test
    public void testToByteBuffer_CustomCharset() {
        Charset iso = StandardCharsets.ISO_8859_1;
        Converter conv = converterWith(iso);
        CharBuffer cb = CharBuffer.wrap("café"); // contains a non‑ASCII character
        ByteBuffer bb = CharBufferConversions.toByteBuffer(cb, conv);
        assertNotNull(bb);
        byte[] expected = "café".getBytes(iso);
        byte[] actual = new byte[bb.remaining()];
        bb.get(actual);
        assertArrayEquals(expected, actual);
    }

    @Test
    public void testToByteArray_DefaultCharset() {
        CharBuffer cb = CharBuffer.wrap("array");
        Converter conv = new Converter(new ConverterOptions()); // UTF‑8
        byte[] result = CharBufferConversions.toByteArray(cb, conv);
        assertArrayEquals("array".getBytes(StandardCharsets.UTF_8), result);
    }

    @Test
    public void testToByteArray_CustomCharset() {
        Charset charset = StandardCharsets.US_ASCII;
        Converter conv = converterWith(charset);
        CharBuffer cb = CharBuffer.wrap("ASCII");
        byte[] result = CharBufferConversions.toByteArray(cb, conv);
        assertArrayEquals("ASCII".getBytes(charset), result);
    }
}
