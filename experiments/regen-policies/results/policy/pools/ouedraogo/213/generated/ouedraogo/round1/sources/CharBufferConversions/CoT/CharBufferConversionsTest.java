package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.Charset;
import java.util.Map;

import static org.junit.Assert.*;

public class CharBufferConversionsTest {

    /** Helper to create a Converter with the default charset (UTF‑8). */
    private static Converter createDefaultConverter() {
        // ConverterOptions has a public no‑arg constructor in the library.
        // The default charset used by the library is UTF‑8, which is what we need for the tests.
        ConverterOptions options = new ConverterOptions();
        return new Converter(options);
    }

    /* ----------------------------------------------------
     *  List of public (package‑private static) methods under test
     * ----------------------------------------------------
     *
     * static CharBuffer toCharBuffer(Object from, Converter converter)
     * static byte[]      toByteArray(Object from, Converter converter)
     * static ByteBuffer  toByteBuffer(Object from, Converter converter)
     * static String      toString(Object from, Converter converter)
     * static char[]      toCharArray(Object from, Converter converter)
     * static StringBuffer toStringBuffer(Object from, Converter converter)
     * static StringBuilder toStringBuilder(Object from, Converter converter)
     * static Map<?,?>   toMap(Object from, Converter converter)
     *
     */

    /* ----------------------------------------------------
     *  Basic functionality tests
     * ---------------------------------------------------- */

    @Test
    public void testToCharBufferReturnsReadOnlyBuffer() {
        Converter converter = createDefaultConverter();
        CharBuffer original = CharBuffer.wrap("testing");
        CharBuffer result = CharBufferConversions.toCharBuffer(original, converter);

        assertNotNull(result);
        // the returned buffer must be read‑only
        assertTrue(result.isReadOnly());
        // content must be identical
        assertEquals(original.toString(), result.toString());
    }

    @Test
    public void testToStringProducesCorrectString() {
        Converter converter = createDefaultConverter();
        CharBuffer source = CharBuffer.wrap("hello world");
        String result = CharBufferConversions.toString(source, converter);
        assertEquals("hello world", result);
    }

    @Test
    public void testToStringBufferCreatesEquivalentBuffer() {
        Converter converter = createDefaultConverter();
        CharBuffer source = CharBuffer.wrap("buffer test");
        StringBuffer sb = CharBufferConversions.toStringBuffer(source, converter);
        assertEquals("buffer test", sb.toString());
    }

    @Test
    public void testToStringBuilderCreatesEquivalentBuilder() {
        Converter converter = createDefaultConverter();
        CharBuffer source = CharBuffer.wrap("builder test");
        StringBuilder sb = CharBufferConversions.toStringBuilder(source, converter);
        assertEquals("builder test", sb.toString());
    }

    @Test
    public void testToCharArrayCopiesAllCharacters() {
        Converter converter = createDefaultConverter();
        CharBuffer source = CharBuffer.wrap("chararray");
        char[] result = CharBufferConversions.toCharArray(source, converter);
        assertArrayEquals("chararray".toCharArray(), result);
    }

    @Test
    public void testToByteBufferEncodesUsingConverterCharset() {
        Converter converter = createDefaultConverter();
        CharBuffer source = CharBuffer.wrap("utf‑8 ✓");
        ByteBuffer byteBuffer = CharBufferConversions.toByteBuffer(source, converter);

        Charset charset = converter.getOptions().getCharset();
        byte[] expected = source.toString().getBytes(charset);
        byte[] actual = new byte[byteBuffer.remaining()];
        byteBuffer.get(actual);

        assertArrayEquals(expected, actual);
    }

    @Test
    public void testToByteArrayDelegatesToByteBufferConversions() {
        Converter converter = createDefaultConverter();
        CharBuffer source = CharBuffer.wrap("bytearray");
        byte[] result = CharBufferConversions.toByteArray(source, converter);

        Charset charset = converter.getOptions().getCharset();
        byte[] expected = source.toString().getBytes(charset);
        assertArrayEquals(expected, result);
    }

    @Test
    public void testToMapWrapsStringValueUnderKeyVALUE() {
        Converter converter = createDefaultConverter();
        CharBuffer source = CharBuffer.wrap("map value");
        Map<?,?> map = CharBufferConversions.toMap(source, converter);

        assertNotNull(map);
        assertTrue(map.containsKey(MapConversions.VALUE));
        assertEquals("map value", map.get(MapConversions.VALUE));
    }

    /* ----------------------------------------------------
     *  Edge‑case and exception handling tests
     * ---------------------------------------------------- */

    @Test
    public void testToCharArrayWithEmptyBufferReturnsEmptyArray() {
        Converter converter = createDefaultConverter();
        CharBuffer empty = CharBuffer.wrap("");
        char[] result = CharBufferConversions.toCharArray(empty, converter);
        assertNotNull(result);
        assertEquals(0, result.length);
    }

    @Test
    public void testToCharArrayWithNoRemainingReturnsEmptyArray() {
        Converter converter = createDefaultConverter();
        CharBuffer buf = CharBuffer.wrap("abc");
        // consume the buffer so that hasRemaining() is false
        while (buf.hasRemaining()) {
            buf.get();
        }
        char[] result = CharBufferConversions.toCharArray(buf, converter);
        assertNotNull(result);
        assertEquals(0, result.length);
    }

    @Test(expected = NullPointerException.class)
    public void testToCharBuffer_NullFromThrowsNPE() {
        Converter converter = createDefaultConverter();
        CharBufferConversions.toCharBuffer(null, converter);
    }

    @Test(expected = NullPointerException.class)
    public void testToString_NullFromThrowsNPE() {
        Converter converter = createDefaultConverter();
        CharBufferConversions.toString(null, converter);
    }

    @Test(expected = NullPointerException.class)
    public void testToByteBuffer_NullFromThrowsNPE() {
        Converter converter = createDefaultConverter();
        CharBufferConversions.toByteBuffer(null, converter);
    }

    @Test(expected = NullPointerException.class)
    public void testToByteArray_NullFromThrowsNPE() {
        Converter converter = createDefaultConverter();
        CharBufferConversions.toByteArray(null, converter);
    }

    @Test(expected = NullPointerException.class)
    public void testToCharArray_NullFromThrowsNPE() {
        Converter converter = createDefaultConverter();
        CharBufferConversions.toCharArray(null, converter);
    }

    @Test(expected = NullPointerException.class)
    public void testToStringBuffer_NullFromThrowsNPE() {
        Converter converter = createDefaultConverter();
        CharBufferConversions.toStringBuffer(null, converter);
    }

    @Test(expected = NullPointerException.class)
    public void testToStringBuilder_NullFromThrowsNPE() {
        Converter converter = createDefaultConverter();
        CharBufferConversions.toStringBuilder(null, converter);
    }

    @Test(expected = NullPointerException.class)
    public void testToMap_NullFromThrowsNPE() {
        Converter converter = createDefaultConverter();
        CharBufferConversions.toMap(null, converter);
    }

    @Test(expected = ClassCastException.class)
    public void testToCharBuffer_WithWrongTypeThrowsClassCastException() {
        Converter converter = createDefaultConverter();
        // Passing a String (not a CharBuffer) should cause a ClassCastException
        CharBufferConversions.toCharBuffer("not a CharBuffer", converter);
    }

    @Test(expected = ClassCastException.class)
    public void testToString_WithWrongTypeThrowsClassCastException() {
        Converter converter = createDefaultConverter();
        CharBufferConversions.toString(12345, converter);
    }

    @Test(expected = ClassCastException.class)
    public void testToCharArray_WithWrongTypeThrowsClassCastException() {
        Converter converter = createDefaultConverter();
        CharBufferConversions.toCharArray(new Object(), converter);
    }

    @Test(expected = ClassCastException.class)
    public void testToByteBuffer_WithWrongTypeThrowsClassCastException() {
        Converter converter = createDefaultConverter();
        CharBufferConversions.toByteBuffer(new Object(), converter);
    }

    @Test(expected = ClassCastException.class)
    public void testToByteArray_WithWrongTypeThrowsClassCastException() {
        Converter converter = createDefaultConverter();
        CharBufferConversions.toByteArray(new Object(), converter);
    }

    @Test(expected = ClassCastException.class)
    public void testToStringBuffer_WithWrongTypeThrowsClassCastException() {
        Converter converter = createDefaultConverter();
        CharBufferConversions.toStringBuffer(new Object(), converter);
    }

    @Test(expected = ClassCastException.class)
    public void testToStringBuilder_WithWrongTypeThrowsClassCastException() {
        Converter converter = createDefaultConverter();
        CharBufferConversions.toStringBuilder(new Object(), converter);
    }

    @Test(expected = ClassCastException.class)
    public void testToMap_WithWrongTypeThrowsClassCastException() {
        Converter converter = createDefaultConverter();
        CharBufferConversions.toMap(new Object(), converter);
    }
}
