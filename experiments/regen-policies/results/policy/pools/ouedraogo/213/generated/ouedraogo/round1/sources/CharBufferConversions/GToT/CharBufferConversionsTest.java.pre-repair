package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import com.cedarsoftware.util.convert.MapConversions;
import org.junit.Test;

import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.Charset;
import java.util.Map;

import static org.junit.Assert.*;

public class CharBufferConversionsTest {

    /** Helper to create a default Converter instance. */
    private static Converter createDefaultConverter() {
        // ConverterOptions is assumed to have a public no‑arg constructor.
        // The default charset is typically UTF‑8, but we use whatever the options provide.
        return new Converter(new ConverterOptions());
    }

    /** -----------------------------------------------------------------------
     *  List of public static methods in CharBufferConversions (package‑private class):
     *
     *  1. static CharBuffer toCharBuffer(Object from, Converter converter)
     *  2. static byte[]   toByteArray(Object from, Converter converter)
     *  3. static ByteBuffer toByteBuffer(Object from, Converter converter)
     *  4. static String   toString(Object from, Converter converter)
     *  5. static char[]   toCharArray(Object from, Converter converter)
     *  6. static StringBuffer toStringBuffer(Object from, Converter converter)
     *  7. static StringBuilder toStringBuilder(Object from, Converter converter)
     *  8. static Map<?,?> toMap(Object from, Converter converter)
     *  -----------------------------------------------------------------------
     */

    /* -----------------------------------------------------------------------
     *  Basic functionality tests
     * -------------------------------------------------------------------- */

    @Test
    public void testToCharBuffer_returnsReadOnlyBufferWithSameContent() {
        Converter converter = createDefaultConverter();
        CharBuffer original = CharBuffer.wrap("JUnit".toCharArray());

        CharBuffer result = CharBufferConversions.toCharBuffer(original, converter);

        assertNotNull(result);
        assertTrue("Resulting CharBuffer must be read‑only", result.isReadOnly());
        assertEquals("Content must be identical", original.toString(), result.toString());

        // Ensure the original buffer's position/limit were not altered
        assertEquals(0, original.position());
        assertEquals(original.limit(), original.capacity());
    }

    @Test
    public void testToByteArray_matchesCharsetEncoding() {
        Converter converter = createDefaultConverter();
        CharBuffer source = CharBuffer.wrap("Hello, world!".toCharArray());

        byte[] bytes = CharBufferConversions.toByteArray(source, converter);
        Charset charset = converter.getOptions().getCharset();

        assertArrayEquals("Byte array must equal string encoded with converter charset",
                "Hello, world!".getBytes(charset), bytes);
    }

    @Test
    public void testToByteBuffer_encodesCorrectly() {
        Converter converter = createDefaultConverter();
        CharBuffer source = CharBuffer.wrap("EncodeMe".toCharArray());

        ByteBuffer buffer = CharBufferConversions.toByteBuffer(source, converter);
        Charset charset = converter.getOptions().getCharset();

        byte[] expected = "EncodeMe".getBytes(charset);
        byte[] actual = new byte[buffer.remaining()];
        buffer.get(actual);

        assertArrayEquals("ByteBuffer content must match encoded string", expected, actual);
    }

    @Test
    public void testToString_returnsExactString() {
        Converter converter = createDefaultConverter();
        CharBuffer source = CharBuffer.wrap("StringValue".toCharArray());

        String result = CharBufferConversions.toString(source, converter);
        assertEquals("String conversion must return the same characters", "StringValue", result);
    }

    @Test
    public void testToCharArray_nonEmptyBuffer() {
        Converter converter = createDefaultConverter();
        CharBuffer source = CharBuffer.wrap("abcde".toCharArray());

        char[] chars = CharBufferConversions.toCharArray(source, converter);
        assertArrayEquals(new char[]{'a', 'b', 'c', 'd', 'e'}, chars);
    }

    @Test
    public void testToCharArray_emptyBuffer_returnsEmptyArray() {
        Converter converter = createDefaultConverter();
        CharBuffer empty = CharBuffer.wrap(new char[0]);

        char[] result = CharBufferConversions.toCharArray(empty, converter);
        assertNotNull(result);
        assertEquals(0, result.length);
    }

    @Test
    public void testToStringBuffer_createsCorrectBuffer() {
        Converter converter = createDefaultConverter();
        CharBuffer source = CharBuffer.wrap("Buffer".toCharArray());

        StringBuffer sb = CharBufferConversions.toStringBuffer(source, converter);
        assertEquals("StringBuffer content must match source", "Buffer", sb.toString());
    }

    @Test
    public void testToStringBuilder_createsCorrectBuilder() {
        Converter converter = createDefaultConverter();
        CharBuffer source = CharBuffer.wrap("Builder".toCharArray());

        StringBuilder sb = CharBufferConversions.toStringBuilder(source, converter);
        assertEquals("StringBuilder content must match source", "Builder", sb.toString());
    }

    @Test
    public void testToMap_containsValueKeyWithString() {
        Converter converter = createDefaultConverter();
        CharBuffer source = CharBuffer.wrap("MapValue".toCharArray());

        Map<?, ?> map = CharBufferConversions.toMap(source, converter);
        assertNotNull(map);
        assertTrue("Map must contain the VALUE key", map.containsKey(MapConversions.VALUE));
        assertEquals("Map value must be the string representation",
                "MapValue", map.get(MapConversions.VALUE));
    }

    /* -----------------------------------------------------------------------
     *  Edge‑case & exception handling tests
     * -------------------------------------------------------------------- */

    @Test(expected = ClassCastException.class)
    public void testToCharBuffer_withInvalidObject_throwsClassCastException() {
        Converter converter = createDefaultConverter();
        // Passing a String (not a CharBuffer) should cause a ClassCastException
        CharBufferConversions.toCharBuffer("NotACharBuffer", converter);
    }

    @Test(expected = NullPointerException.class)
    public void testToCharBuffer_withNull_throwsNullPointerException() {
        Converter converter = createDefaultConverter();
        CharBufferConversions.toCharBuffer(null, converter);
    }

    @Test
    public void testToCharArray_bufferWithNoRemaining_returnsEmptyArray() {
        Converter converter = createDefaultConverter();
        CharBuffer buffer = CharBuffer.wrap("xyz".toCharArray());
        // Move position to limit so there are no remaining characters
        buffer.position(buffer.limit());

        char[] result = CharBufferConversions.toCharArray(buffer, converter);
        assertNotNull(result);
        assertEquals(0, result.length);
    }

    @Test
    public void testToByteArray_emptyCharBuffer_returnsEmptyArray() {
        Converter converter = createDefaultConverter();
        CharBuffer empty = CharBuffer.wrap(new char[0]);

        byte[] bytes = CharBufferConversions.toByteArray(empty, converter);
        assertNotNull(bytes);
        assertEquals(0, bytes.length);
    }

    @Test
    public void testToByteBuffer_readOnlyCharBuffer_behaviourIsSame() {
        Converter converter = createDefaultConverter();
        CharBuffer source = CharBuffer.wrap("ReadOnly".toCharArray()).asReadOnlyBuffer();

        ByteBuffer buffer = CharBufferConversions.toByteBuffer(source, converter);
        Charset charset = converter.getOptions().getCharset();

        byte[] expected = "ReadOnly".getBytes(charset);
        byte[] actual = new byte[buffer.remaining()];
        buffer.get(actual);
        assertArrayEquals(expected, actual);
    }

    @Test
    public void testToString_withEmptyCharBuffer_returnsEmptyString() {
        Converter converter = createDefaultConverter();
        CharBuffer empty = CharBuffer.wrap(new char[0]);

        String result = CharBufferConversions.toString(empty, converter);
        assertEquals("", result);
    }
}
