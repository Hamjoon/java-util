package com.cedarsoftware.util.convert;

import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ByteArrayConversionsTest {

    /** Helper to create a Converter with default options (charset defaults to UTF‑8). */
    private static Converter defaultConverter() {
        // ConverterOptions is assumed to have a public no‑arg constructor.
        return new Converter(new ConverterOptions());
    }

    @Test
    public void toString_nullInput_returnsEmptyString() {
        Converter conv = defaultConverter();
        String result = ByteArrayConversions.toString(null, conv);
        assertThat(result, is(StringUtilities.EMPTY));
    }

    @Test
    public void toString_emptyByteArray_returnsEmptyString() {
        Converter conv = defaultConverter();
        byte[] empty = new byte[0];
        String result = ByteArrayConversions.toString(empty, conv);
        assertEquals("", result);
    }

    @Test
    public void toString_regularBytes_returnsCorrectString() {
        Converter conv = defaultConverter();
        byte[] data = "Hello, World!".getBytes();
        String result = ByteArrayConversions.toString(data, conv);
        assertEquals("Hello, World!", result);
    }

    @Test
    public void toByteBuffer_wrapsByteArrayCorrectly() {
        Converter conv = defaultConverter();
        byte[] data = {10, 20, 30, 40, 50};
        ByteBuffer buffer = ByteArrayConversions.toByteBuffer(data, conv);
        assertNotNull(buffer);
        assertEquals(data.length, buffer.remaining());
        byte[] extracted = new byte[data.length];
        buffer.get(extracted);
        assertArrayEquals(data, extracted);
    }

    @Test(expected = NullPointerException.class)
    public void toByteBuffer_nullInput_throwsNPE() {
        Converter conv = defaultConverter();
        ByteArrayConversions.toByteBuffer(null, conv);
    }

    @Test
    public void toCharBuffer_returnsCorrectCharBuffer() {
        Converter conv = defaultConverter();
        byte[] data = "abcXYZ".getBytes();
        CharBuffer charBuf = ByteArrayConversions.toCharBuffer(data, conv);
        assertNotNull(charBuf);
        assertEquals("abcXYZ", charBuf.toString());
    }

    @Test
    public void toCharArray_returnsCorrectCharArray() {
        Converter conv = defaultConverter();
        byte[] data = "Test123".getBytes();
        char[] chars = ByteArrayConversions.toCharArray(data, conv);
        assertArrayEquals("Test123".toCharArray(), chars);
    }

    @Test
    public void toStringBuffer_returnsCorrectStringBuffer() {
        Converter conv = defaultConverter();
        byte[] data = "BufferContent".getBytes();
        StringBuffer sb = ByteArrayConversions.toStringBuffer(data, conv);
        assertNotNull(sb);
        assertEquals("BufferContent", sb.toString());
    }

    @Test
    public void toStringBuilder_returnsCorrectStringBuilder() {
        Converter conv = defaultConverter();
        byte[] data = "BuilderContent".getBytes();
        StringBuilder sb = ByteArrayConversions.toStringBuilder(data, conv);
        assertNotNull(sb);
        assertEquals("BuilderContent", sb.toString());
    }

    @Test
    public void toString_nonAsciiCharacters_preservesEncoding() {
        Converter conv = defaultConverter();
        // Using characters outside the ASCII range.
        String original = "Привет 🌍";
        byte[] bytes = original.getBytes(); // default charset (UTF‑8)
        String result = ByteArrayConversions.toString(bytes, conv);
        assertEquals(original, result);
    }

    @Test
    public void toCharBuffer_nonAsciiCharacters_preservesEncoding() {
        Converter conv = defaultConverter();
        String original = "¡Hola! 你好";
        byte[] bytes = original.getBytes(); // default charset (UTF‑8)
        CharBuffer buffer = ByteArrayConversions.toCharBuffer(bytes, conv);
        assertEquals(original, buffer.toString());
    }
}
