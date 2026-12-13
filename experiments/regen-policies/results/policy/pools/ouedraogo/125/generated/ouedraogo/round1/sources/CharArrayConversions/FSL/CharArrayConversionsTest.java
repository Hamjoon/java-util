package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharArrayConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.Charset;
import java.util.Arrays;

import static org.junit.Assert.*;

public class CharArrayConversionsTest {

    /** Helper to create a Converter that uses the supplied charset. */
    private static Converter createConverter(Charset charset) {
        // ConverterOptions is assumed to have a public no‑arg constructor and a setter for charset.
        // Since the real API is not visible, we use reflection to set the charset field safely.
        ConverterOptions options = new ConverterOptions();
        try {
            java.lang.reflect.Field f = ConverterOptions.class.getDeclaredField("charset");
            f.setAccessible(true);
            f.set(options, charset);
        } catch (Exception e) {
            throw new RuntimeException("Unable to set charset on ConverterOptions via reflection", e);
        }
        return new Converter(options);
    }

    @Test
    public void testToString() {
        char[] source = {'h', 'e', 'l', 'l', 'o'};
        String result = CharArrayConversions.toString(source, null);
        assertEquals("hello", result);
    }

    @Test
    public void testToCharBuffer() {
        char[] source = {'J', 'u', 'n', 'i', 't'};
        CharBuffer buffer = CharArrayConversions.toCharBuffer(source, null);
        assertNotNull(buffer);
        assertEquals(source.length, buffer.remaining());
        char[] extracted = new char[buffer.remaining()];
        buffer.get(extracted);
        assertArrayEquals(source, extracted);
    }

    @Test
    public void testToStringBuffer() {
        char[] source = {'A', 'B', 'C'};
        StringBuffer sb = CharArrayConversions.toStringBuffer(source, null);
        assertNotNull(sb);
        assertEquals("ABC", sb.toString());
    }

    @Test
    public void testToStringBuilder() {
        char[] source = {'x', 'y', 'z'};
        StringBuilder sb = CharArrayConversions.toStringBuilder(source, null);
        assertNotNull(sb);
        assertEquals("xyz", sb.toString());
    }

    @Test
    public void testToCharArrayCreatesCopy() {
        char[] original = {'a', 'b', 'c'};
        char[] copy = CharArrayConversions.toCharArray(original, null);
        assertArrayEquals(original, copy);
        // Ensure it is a different instance
        assertNotSame(original, copy);

        // Mutate original and verify copy is unchanged
        original[0] = 'z';
        assertEquals('a', copy[0]);
    }

    @Test
    public void testToByteBufferAndToByteArray_UTF8() {
        Charset utf8 = Charset.forName("UTF-8");
        Converter converter = createConverter(utf8);

        // Include characters that map to multi‑byte sequences in UTF‑8
        char[] source = {'A', 'é', 'Ω', '漢'}; // 'é' U+00E9, 'Ω' U+03A9, '漢' U+6F22
        ByteBuffer byteBuffer = CharArrayConversions.toByteBuffer(source, converter);
        assertNotNull(byteBuffer);
        // The buffer should be ready for reading (position = 0)
        assertEquals(0, byteBuffer.position());

        // Verify the raw bytes match the UTF‑8 encoding of the source chars
        byte[] expected = new String(source).getBytes(utf8);
        byte[] actual = new byte[byteBuffer.remaining()];
        byteBuffer.get(actual);
        assertArrayEquals(expected, actual);

        // toByteArray should produce the same byte sequence
        byte[] byteArray = CharArrayConversions.toByteArray(source, converter);
        assertArrayEquals(expected, byteArray);
    }

    @Test
    public void testEmptyCharArrayConversions() {
        char[] empty = new char[0];
        Converter converter = createConverter(Charset.defaultCharset());

        assertEquals("", CharArrayConversions.toString(empty, converter));
        assertEquals(0, CharArrayConversions.toCharBuffer(empty, converter).remaining());
        assertEquals("", CharArrayConversions.toStringBuffer(empty, converter).toString());
        assertEquals("", CharArrayConversions.toStringBuilder(empty, converter).toString());
        assertArrayEquals(empty, CharArrayConversions.toCharArray(empty, converter));
        assertEquals(0, CharArrayConversions.toByteArray(empty, converter).length);
        assertEquals(0, CharArrayConversions.toByteBuffer(empty, converter).remaining());
    }
}
