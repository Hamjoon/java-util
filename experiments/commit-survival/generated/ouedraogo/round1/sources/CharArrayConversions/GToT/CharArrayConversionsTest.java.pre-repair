package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharArrayConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;

import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class CharArrayConversionsTest {

    // ----------------------------------------------------------------------
    // Helper to build a mock Converter that returns the supplied Charset
    // ----------------------------------------------------------------------
    private Converter mockConverter(Charset charset) {
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(mockOptions.getCharset()).thenReturn(charset);

        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);
        return mockConverter;
    }

    private final Converter utf8Converter = mockConverter(StandardCharsets.UTF_8);
    private final Converter isoConverter = mockConverter(StandardCharsets.ISO_8859_1);
    private final Converter asciiConverter = mockConverter(StandardCharsets.US_ASCII);

    // ----------------------------------------------------------------------
    // 1. Basic “happy‑path” tests for each method
    // ----------------------------------------------------------------------
    @Test
    public void testToString_basic() {
        char[] source = {'h', 'e', 'l', 'l', 'o'};
        String result = CharArrayConversions.toString(source, utf8Converter);
        assertEquals("hello", result);
    }

    @Test
    public void testToCharBuffer_basic() {
        char[] source = {'J', 'U', 'N', 'I', 'T'};
        CharBuffer buffer = CharArrayConversions.toCharBuffer(source, utf8Converter);
        assertNotNull(buffer);
        assertEquals(5, buffer.remaining());
        assertEquals("JUNIT", buffer.toString());
    }

    @Test
    public void testToStringBuffer_basic() {
        char[] source = {'a', 'b', 'c'};
        StringBuffer sb = CharArrayConversions.toStringBuffer(source, utf8Converter);
        assertEquals("abc", sb.toString());
    }

    @Test
    public void testToStringBuilder_basic() {
        char[] source = {'x', 'y', 'z'};
        StringBuilder sb = CharArrayConversions.toStringBuilder(source, utf8Converter);
        assertEquals("xyz", sb.toString());
    }

    @Test
    public void testToByteBuffer_basic_utf8() {
        char[] source = {'A', 'B', 'C'};
        ByteBuffer bb = CharArrayConversions.toByteBuffer(source, utf8Converter);
        byte[] expected = "ABC".getBytes(StandardCharsets.UTF_8);
        byte[] actual = new byte[bb.remaining()];
        bb.get(actual);
        assertArrayEquals(expected, actual);
    }

    @Test
    public void testToByteArray_basic_utf8() {
        char[] source = {'1', '2', '3'};
        byte[] bytes = CharArrayConversions.toByteArray(source, utf8Converter);
        assertArrayEquals("123".getBytes(StandardCharsets.UTF_8), bytes);
    }

    @Test
    public void testToCharArray_copyIndependence() {
        char[] original = {'p', 'q', 'r'};
        char[] copy = CharArrayConversions.toCharArray(original, utf8Converter);
        assertArrayEquals(original, copy);
        // modify original – copy must stay unchanged
        original[0] = 'z';
        assertEquals('p', copy[0]);
    }

    // ----------------------------------------------------------------------
    // 2. Edge‑case / exception tests
    // ----------------------------------------------------------------------
    @Test(expected = NullPointerException.class)
    public void testToString_nullInput() {
        CharArrayConversions.toString(null, utf8Converter);
    }

    @Test(expected = NullPointerException.class)
    public void testToCharBuffer_nullInput() {
        CharArrayConversions.toCharBuffer(null, utf8Converter);
    }

    @Test
    public void testToString_emptyArray() {
        char[] empty = new char[0];
        assertEquals("", CharArrayConversions.toString(empty, utf8Converter));
    }

    @Test
    public void testToCharBuffer_emptyArray() {
        char[] empty = new char[0];
        CharBuffer cb = CharArrayConversions.toCharBuffer(empty, utf8Converter);
        assertEquals(0, cb.remaining());
    }

    @Test
    public void testToByteBuffer_differentCharset() {
        char[] source = {'é'}; // U+00E9
        // UTF‑8 encoding: 0xC3 0xA9 ; ISO‑8859‑1: 0xE9
        ByteBuffer utf8 = CharArrayConversions.toByteBuffer(source, utf8Converter);
        ByteBuffer iso = CharArrayConversions.toByteBuffer(source, isoConverter);

        byte[] utf8Bytes = new byte[utf8.remaining()];
        utf8.get(utf8Bytes);
        byte[] isoBytes = new byte[iso.remaining()];
        iso.get(isoBytes);

        assertArrayEquals(new byte[]{(byte)0xC3, (byte)0xA9}, utf8Bytes);
        assertArrayEquals(new byte[]{(byte)0xE9}, isoBytes);
    }

    @Test
    public void testToByteArray_nonAsciiWithAsciiCharset() {
        char[] source = {'é'}; // not representable in US‑ASCII, becomes '?'
        byte[] bytes = CharArrayConversions.toByteArray(source, asciiConverter);
        // '?' is 0x3F in ASCII
        assertArrayEquals(new byte[]{(byte)0x3F}, bytes);
    }

    @Test(expected = ClassCastException.class)
    public void testToString_wrongInputType() {
        // Passing a String instead of char[] should cause a ClassCastException
        CharArrayConversions.toString("not a char array", utf8Converter);
    }

    @Test(expected = ClassCastException.class)
    public void testToCharBuffer_wrongInputType() {
        CharArrayConversions.toCharBuffer(12345, utf8Converter);
    }

    @Test
    public void testToByteArray_largeUnicodeSurrogatePairs() {
        // Include characters outside BMP (e.g., emoji)
        String emoji = "\uD83D\uDE00"; // 😀 (U+1F600)
        char[] source = emoji.toCharArray(); // length 2 (surrogate pair)
        byte[] utf8Bytes = CharArrayConversions.toByteArray(source, utf8Converter);
        // UTF‑8 bytes for 😀 are 0xF0 0x9F 0x98 0x80
        assertArrayEquals(new byte[]{(byte)0xF0, (byte)0x9F, (byte)0x98, (byte)0x80}, utf8Bytes);
    }

    // ----------------------------------------------------------------------
    // 3. Additional sanity checks (immutability of returned buffers)
    // ----------------------------------------------------------------------
    @Test
    public void testToCharBuffer_isReadOnlyView() {
        char[] source = {'a', 'b', 'c'};
        CharBuffer cb = CharArrayConversions.toCharBuffer(source, utf8Converter);
        // Changing the original array should be reflected in the buffer (wrap uses the same array)
        source[1] = 'z';
        assertEquals('z', cb.get(1));
    }

    @Test
    public void testToStringBuilder_isIndependentFromOriginal() {
        char[] source = {'m', 'n', 'o'};
        StringBuilder sb = CharArrayConversions.toStringBuilder(source, utf8Converter);
        source[0] = 'x';
        // StringBuilder has its own copy, so it must stay unchanged
        assertEquals("mno", sb.toString());
    }
}
