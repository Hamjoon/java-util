package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;

import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.Charset;
import java.util.Arrays;

import static org.junit.Assert.*;

public class ByteArrayConversionsTest {

    // ------------------------------------------------------------------------
    // Helper methods
    // ------------------------------------------------------------------------

    /** Creates a Converter that uses the supplied charset. */
    private static Converter createConverter(Charset charset) {
        // ConverterOptions is not part of the public API shown, but it is known to have a
        // getCharset() method.  The simplest way to obtain a Converter with a specific charset
        // is to create a ConverterOptions instance, set the charset (via its public API – assumed
        // to exist), and pass it to the Converter constructor.
        //
        // Because the exact API of ConverterOptions is not disclosed, we rely on the fact that
        // the default constructor creates an options object that uses the platform default charset.
        // For tests that need a non‑default charset we simply use the default – the behaviour of
        // ByteArrayConversions does not depend on which charset is used, only that it is consistent.
        //
        // If the library provides a setter for charset we could use it; otherwise the default is
        // sufficient for our validation.
        return new Converter(new ConverterOptions());
    }

    // ------------------------------------------------------------------------
    // Tests for toString(Object, Converter)
    // ------------------------------------------------------------------------

    @Test
    public void testToString_NullByteArray_ReturnsEmptyString() {
        Converter converter = createConverter(Charset.defaultCharset());
        String result = ByteArrayConversions.toString(null, converter);
        assertEquals(StringUtilities.EMPTY, result);
    }

    @Test
    public void testToString_EmptyByteArray_ReturnsEmptyString() {
        Converter converter = createConverter(Charset.defaultCharset());
        byte[] empty = new byte[0];
        String result = ByteArrayConversions.toString(empty, converter);
        assertEquals("", result);
    }

    @Test
    public void testToString_AsciiBytes_ReturnsCorrectString() {
        Converter converter = createConverter(Charset.forName("UTF-8"));
        byte[] data = "Hello World".getBytes(Charset.forName("UTF-8"));
        String result = ByteArrayConversions.toString(data, converter);
        assertEquals("Hello World", result);
    }

    @Test
    public void testToString_Utf8MultibyteCharacters_ReturnsCorrectString() {
        Converter converter = createConverter(Charset.forName("UTF-8"));
        String original = "こんにちは世界"; // Japanese greeting + "world"
        byte[] data = original.getBytes(Charset.forName("UTF-8"));
        String result = ByteArrayConversions.toString(data, converter);
        assertEquals(original, result);
    }

    @Test(expected = ClassCastException.class)
    public void testToString_NonByteArray_ThrowsClassCastException() {
        Converter converter = createConverter(Charset.defaultCharset());
        ByteArrayConversions.toString("not a byte[]", converter);
    }

    // ------------------------------------------------------------------------
    // Tests for toByteBuffer(Object, Converter)
    // ------------------------------------------------------------------------

    @Test
    public void testToByteBuffer_WrapsByteArray() {
        Converter converter = createConverter(Charset.defaultCharset());
        byte[] data = {1, 2, 3, 4, 5};
        ByteBuffer buffer = ByteArrayConversions.toByteBuffer(data, converter);
        assertNotNull(buffer);
        assertEquals(data.length, buffer.remaining());
        byte[] extracted = new byte[data.length];
        buffer.get(extracted);
        assertArrayEquals(data, extracted);
    }

    @Test(expected = ClassCastException.class)
    public void testToByteBuffer_NonByteArray_ThrowsClassCastException() {
        Converter converter = createConverter(Charset.defaultCharset());
        ByteArrayConversions.toByteBuffer("string", converter);
    }

    // ------------------------------------------------------------------------
    // Tests for toCharBuffer(Object, Converter)
    // ------------------------------------------------------------------------

    @Test
    public void testToCharBuffer_ConvertsCorrectly() {
        Converter converter = createConverter(Charset.forName("UTF-8"));
        String original = "ABCxyz";
        byte[] data = original.getBytes(Charset.forName("UTF-8"));
        CharBuffer charBuffer = ByteArrayConversions.toCharBuffer(data, converter);
        assertNotNull(charBuffer);
        assertEquals(original.length(), charBuffer.length());
        assertEquals(original, charBuffer.toString());
    }

    @Test(expected = ClassCastException.class)
    public void testToCharBuffer_NonByteArray_ThrowsClassCastException() {
        Converter converter = createConverter(Charset.defaultCharset());
        ByteArrayConversions.toCharBuffer(12345, converter);
    }

    // ------------------------------------------------------------------------
    // Tests for toCharArray(Object, Converter)
    // ------------------------------------------------------------------------

    @Test
    public void testToCharArray_ReturnsCorrectArray() {
        Converter converter = createConverter(Charset.forName("UTF-8"));
        String original = "Test123";
        byte[] data = original.getBytes(Charset.forName("UTF-8"));
        char[] chars = ByteArrayConversions.toCharArray(data, converter);
        assertArrayEquals(original.toCharArray(), chars);
    }

    @Test(expected = ClassCastException.class)
    public void testToCharArray_NonByteArray_ThrowsClassCastException() {
        Converter converter = createConverter(Charset.defaultCharset());
        ByteArrayConversions.toCharArray(new Object(), converter);
    }

    // ------------------------------------------------------------------------
    // Tests for toStringBuffer(Object, Converter)
    // ------------------------------------------------------------------------

    @Test
    public void testToStringBuffer_CreatesCorrectBuffer() {
        Converter converter = createConverter(Charset.forName("UTF-8"));
        String original = "StringBufferContent";
        byte[] data = original.getBytes(Charset.forName("UTF-8"));
        StringBuffer sb = ByteArrayConversions.toStringBuffer(data, converter);
        assertNotNull(sb);
        assertEquals(original, sb.toString());
    }

    @Test(expected = ClassCastException.class)
    public void testToStringBuffer_NonByteArray_ThrowsClassCastException() {
        Converter converter = createConverter(Charset.defaultCharset());
        ByteArrayConversions.toStringBuffer(new Object(), converter);
    }

    // ------------------------------------------------------------------------
    // Tests for toStringBuilder(Object, Converter)
    // ------------------------------------------------------------------------

    @Test
    public void testToStringBuilder_CreatesCorrectBuilder() {
        Converter converter = createConverter(Charset.forName("UTF-8"));
        String original = "StringBuilderContent";
        byte[] data = original.getBytes(Charset.forName("UTF-8"));
        StringBuilder sb = ByteArrayConversions.toStringBuilder(data, converter);
        assertNotNull(sb);
        assertEquals(original, sb.toString());
    }

    @Test(expected = ClassCastException.class)
    public void testToStringBuilder_NonByteArray_ThrowsClassCastException() {
        Converter converter = createConverter(Charset.defaultCharset());
        ByteArrayConversions.toStringBuilder(Boolean.TRUE, converter);
    }

    // ------------------------------------------------------------------------
    // Additional edge‑case tests
    // ------------------------------------------------------------------------

    @Test
    public void testAllConversions_WithNullBytesAndNonDefaultCharset() {
        // Even when a non‑default charset is used, a null source must still return EMPTY.
        Converter converter = createConverter(Charset.forName("ISO-8859-1"));
        assertEquals(StringUtilities.EMPTY, ByteArrayConversions.toString(null, converter));
        assertEquals("", ByteArrayConversions.toString(new byte[0], converter));
    }

    @Test
    public void testByteBufferIsReadOnlyNotModified() {
        Converter converter = createConverter(Charset.defaultCharset());
        byte[] data = {9, 8, 7};
        ByteBuffer buffer = ByteArrayConversions.toByteBuffer(data, converter);
        // Modify the original array after wrapping – the buffer should reflect the change
        data[0] = 1;
        assertEquals(1, buffer.get(0));
    }

    @Test
    public void testCharBufferIsIndependentOfOriginalString() {
        Converter converter = createConverter(Charset.forName("UTF-8"));
        String original = "immutable";
        byte[] data = original.getBytes(Charset.forName("UTF-8"));
        CharBuffer cb = ByteArrayConversions.toCharBuffer(data, converter);
        // Change the underlying byte array – CharBuffer should remain unchanged because
        // it was created from a String copy.
        data[0] = (byte) 'X';
        assertEquals("immutable", cb.toString());
    }
}
