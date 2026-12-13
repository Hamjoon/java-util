package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharArrayConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import org.mockito.Mockito;

import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class CharArrayConversionsTest {

    /** Helper to create a Converter that uses UTF‑8 charset. */
    private static Converter utf8Converter() {
        Converter converter = Mockito.mock(Converter.class);
        ConverterOptions options = Mockito.mock(ConverterOptions.class);
        Mockito.when(converter.getOptions()).thenReturn(options);
        Mockito.when(options.getCharset()).thenReturn(StandardCharsets.UTF_8);
        return converter;
    }

    @Test
    public void testToString_basic() {
        char[] source = "hello".toCharArray();
        String result = CharArrayConversions.toString(source, utf8Converter());
        assertEquals("hello", result);
    }

    @Test
    public void testToString_empty() {
        char[] source = new char[0];
        String result = CharArrayConversions.toString(source, utf8Converter());
        assertEquals("", result);
    }

    @Test(expected = NullPointerException.class)
    public void testToString_nullInput() {
        CharArrayConversions.toString(null, utf8Converter());
    }

    @Test
    public void testToCharBuffer_basic() {
        char[] source = "world".toCharArray();
        CharBuffer buffer = CharArrayConversions.toCharBuffer(source, utf8Converter());
        assertEquals(CharBuffer.wrap(source), buffer);
        assertEquals(source.length, buffer.remaining());
        for (int i = 0; i < source.length; i++) {
            assertEquals(source[i], buffer.get(i));
        }
    }

    @Test
    public void testToCharBuffer_empty() {
        char[] source = new char[0];
        CharBuffer buffer = CharArrayConversions.toCharBuffer(source, utf8Converter());
        assertEquals(0, buffer.remaining());
    }

    @Test(expected = NullPointerException.class)
    public void testToCharBuffer_nullInput() {
        CharArrayConversions.toCharBuffer(null, utf8Converter());
    }

    @Test
    public void testToStringBuffer_basic() {
        char[] source = "abc".toCharArray();
        StringBuffer sb = CharArrayConversions.toStringBuffer(source, utf8Converter());
        assertEquals("abc", sb.toString());
    }

    @Test
    public void testToStringBuffer_empty() {
        char[] source = new char[0];
        StringBuffer sb = CharArrayConversions.toStringBuffer(source, utf8Converter());
        assertEquals("", sb.toString());
    }

    @Test(expected = NullPointerException.class)
    public void testToStringBuffer_nullInput() {
        CharArrayConversions.toStringBuffer(null, utf8Converter());
    }

    @Test
    public void testToStringBuilder_basic() {
        char[] source = "xyz".toCharArray();
        StringBuilder sb = CharArrayConversions.toStringBuilder(source, utf8Converter());
        assertEquals("xyz", sb.toString());
    }

    @Test
    public void testToStringBuilder_empty() {
        char[] source = new char[0];
        StringBuilder sb = CharArrayConversions.toStringBuilder(source, utf8Converter());
        assertEquals("", sb.toString());
    }

    @Test(expected = NullPointerException.class)
    public void testToStringBuilder_nullInput() {
        CharArrayConversions.toStringBuilder(null, utf8Converter());
    }

    @Test
    public void testToByteBuffer_and_ToByteArray_basic() {
        char[] source = "Hello, UTF‑8!".toCharArray();
        Converter conv = utf8Converter();

        ByteBuffer buffer = CharArrayConversions.toByteBuffer(source, conv);
        // Ensure the buffer contains the correct UTF‑8 bytes
        byte[] expected = "Hello, UTF-8!".getBytes(StandardCharsets.UTF_8);
        byte[] actual = new byte[buffer.remaining()];
        buffer.get(actual);
        assertArrayEquals(expected, actual);

        // toByteArray must return the same byte sequence
        byte[] byteArray = CharArrayConversions.toByteArray(source, conv);
        assertArrayEquals(expected, byteArray);
    }

    @Test
    public void testToByteBuffer_multibyteCharacters() {
        // Emoji characters are encoded as 4‑byte sequences in UTF‑8
        char[] source = "😀🚀".toCharArray(); // two surrogate pairs
        Converter conv = utf8Converter();

        byte[] expected = new String(source).getBytes(StandardCharsets.UTF_8);
        byte[] actual = CharArrayConversions.toByteArray(source, conv);
        assertArrayEquals(expected, actual);
    }

    @Test
    public void testToByteBuffer_empty() {
        char[] source = new char[0];
        Converter conv = utf8Converter();

        ByteBuffer buffer = CharArrayConversions.toByteBuffer(source, conv);
        assertEquals(0, buffer.remaining());

        byte[] byteArray = CharArrayConversions.toByteArray(source, conv);
        assertEquals(0, byteArray.length);
    }

    @Test(expected = NullPointerException.class)
    public void testToByteBuffer_nullInput() {
        CharArrayConversions.toByteBuffer(null, utf8Converter());
    }

    @Test(expected = NullPointerException.class)
    public void testToByteArray_nullInput() {
        CharArrayConversions.toByteArray(null, utf8Converter());
    }

    @Test
    public void testToCharArray_returnsCopy() {
        char[] original = {'a', 'b', 'c'};
        char[] copy = CharArrayConversions.toCharArray(original, utf8Converter());

        // Same content
        assertArrayEquals(original, copy);
        // Different object
        assertNotSame(original, copy);

        // Modifying original must not affect copy
        original[0] = 'z';
        assertEquals('a', copy[0]);
    }

    @Test
    public void testToCharArray_empty() {
        char[] original = new char[0];
        char[] copy = CharArrayConversions.toCharArray(original, utf8Converter());
        assertArrayEquals(original, copy);
        assertNotSame(original, copy);
    }

    @Test(expected = NullPointerException.class)
    public void testToCharArray_nullInput() {
        CharArrayConversions.toCharArray(null, utf8Converter());
    }
}
