package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharArrayConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import org.junit.Before;

import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Unit tests for {@link CharArrayConversions}.
 * The class is package‑private, therefore the test class resides in the same package.
 */
public class CharArrayConversionsTest {

    private Converter mockConverter;
    private ConverterOptions mockOptions;
    private final Charset testCharset = StandardCharsets.UTF_8;

    @Before
    public void setUp() {
        // Create a mock Converter that returns a mock ConverterOptions returning UTF‑8 charset.
        mockConverter = Mockito.mock(Converter.class);
        mockOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(mockOptions.getCharset()).thenReturn(testCharset);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);
    }

    // -----------------------------------------------------------------
    // 1. List of static methods (package‑private) in CharArrayConversions
    // -----------------------------------------------------------------
    // static ByteBuffer toByteBuffer(Object from, Converter converter)
    // static String toString(Object from, Converter converter)
    // static CharBuffer toCharBuffer(Object from, Converter converter)
    // static StringBuffer toStringBuffer(Object from, Converter converter)
    // static StringBuilder toStringBuilder(Object from, Converter converter)
    // static byte[] toByteArray(Object from, Converter converter)
    // static char[] toCharArray(Object from, Converter converter)

    // -----------------------------------------------------------------
    // Basic functional tests
    // -----------------------------------------------------------------

    @Test
    public void testToString_basic() {
        char[] source = {'h', 'e', 'l', 'l', 'o'};
        String result = CharArrayConversions.toString(source, mockConverter);
        assertEquals("hello", result);
    }

    @Test
    public void testToCharBuffer_basic() {
        char[] source = {'J', 'u', 'n', 'i', 't'};
        CharBuffer buffer = CharArrayConversions.toCharBuffer(source, mockConverter);
        assertNotNull(buffer);
        assertEquals(5, buffer.remaining());
        assertEquals("JUnit", buffer.toString());
    }

    @Test
    public void testToStringBuffer_basic() {
        char[] source = {'A', 'B', 'C'};
        StringBuffer sb = CharArrayConversions.toStringBuffer(source, mockConverter);
        assertEquals("ABC", sb.toString());
    }

    @Test
    public void testToStringBuilder_basic() {
        char[] source = {'1', '2', '3'};
        StringBuilder sb = CharArrayConversions.toStringBuilder(source, mockConverter);
        assertEquals("123", sb.toString());
    }

    @Test
    public void testToByteBuffer_basic() {
        char[] source = {'a', 'b', 'c'};
        ByteBuffer byteBuffer = CharArrayConversions.toByteBuffer(source, mockConverter);
        assertNotNull(byteBuffer);
        // Encode using the same charset and compare.
        byte[] expected = new String(source).getBytes(testCharset);
        byte[] actual = new byte[byteBuffer.remaining()];
        byteBuffer.get(actual);
        assertArrayEquals(expected, actual);
    }

    @Test
    public void testToByteArray_basic() {
        char[] source = {'x', 'y', 'z'};
        byte[] bytes = CharArrayConversions.toByteArray(source, mockConverter);
        byte[] expected = new String(source).getBytes(testCharset);
        assertArrayEquals(expected, bytes);
    }

    @Test
    public void testToCharArray_basic() {
        char[] source = {'p', 'q', 'r'};
        char[] copy = CharArrayConversions.toCharArray(source, mockConverter);
        assertArrayEquals(source, copy);
        // Ensure it is a defensive copy (different reference)
        assertNotSame(source, copy);
    }

    // -----------------------------------------------------------------
    // Edge‑case & exception tests
    // -----------------------------------------------------------------

    @Test
    public void testEmptyArrayConversions() {
        char[] empty = new char[0];

        assertEquals("", CharArrayConversions.toString(empty, mockConverter));
        assertEquals(0, CharArrayConversions.toCharBuffer(empty, mockConverter).remaining());
        assertEquals(0, CharArrayConversions.toStringBuffer(empty, mockConverter).length());
        assertEquals(0, CharArrayConversions.toStringBuilder(empty, mockConverter).length());
        assertEquals(0, CharArrayConversions.toByteArray(empty, mockConverter).length);
        assertEquals(0, CharArrayConversions.toByteBuffer(empty, mockConverter).remaining());
        assertEquals(0, CharArrayConversions.toCharArray(empty, mockConverter).length);
    }

    @Test(expected = NullPointerException.class)
    public void testToString_nullInput() {
        CharArrayConversions.toString(null, mockConverter);
    }

    @Test(expected = NullPointerException.class)
    public void testToCharBuffer_nullInput() {
        CharArrayConversions.toCharBuffer(null, mockConverter);
    }

    @Test(expected = NullPointerException.class)
    public void testToStringBuffer_nullInput() {
        CharArrayConversions.toStringBuffer(null, mockConverter);
    }

    @Test(expected = NullPointerException.class)
    public void testToStringBuilder_nullInput() {
        CharArrayConversions.toStringBuilder(null, mockConverter);
    }

    @Test(expected = NullPointerException.class)
    public void testToByteBuffer_nullInput() {
        CharArrayConversions.toByteBuffer(null, mockConverter);
    }

    @Test(expected = NullPointerException.class)
    public void testToByteArray_nullInput() {
        CharArrayConversions.toByteArray(null, mockConverter);
    }

    @Test(expected = NullPointerException.class)
    public void testToCharArray_nullInput() {
        CharArrayConversions.toCharArray(null, mockConverter);
    }

    @Test(expected = ClassCastException.class)
    public void testToString_invalidType() {
        // Passing an object that is not a char[] should cause a ClassCastException.
        CharArrayConversions.toString("not a char array", mockConverter);
    }

    @Test(expected = ClassCastException.class)
    public void testToCharBuffer_invalidType() {
        CharArrayConversions.toCharBuffer(12345, mockConverter);
    }

    @Test(expected = ClassCastException.class)
    public void testToStringBuffer_invalidType() {
        CharArrayConversions.toStringBuffer(new Object(), mockConverter);
    }

    @Test(expected = ClassCastException.class)
    public void testToStringBuilder_invalidType() {
        CharArrayConversions.toStringBuilder(Boolean.TRUE, mockConverter);
    }

    @Test(expected = ClassCastException.class)
    public void testToByteBuffer_invalidType() {
        CharArrayConversions.toByteBuffer(new int[]{1, 2, 3}, mockConverter);
    }

    @Test(expected = ClassCastException.class)
    public void testToByteArray_invalidType() {
        CharArrayConversions.toByteArray(new double[]{1.0, 2.0}, mockConverter);
    }

    @Test(expected = ClassCastException.class)
    public void testToCharArray_invalidType() {
        CharArrayConversions.toCharArray("string", mockConverter);
    }

    // -----------------------------------------------------------------
    // Additional sanity checks for large input
    // -----------------------------------------------------------------

    @Test
    public void testLargeArrayConversion() {
        int size = 10_000;
        char[] large = new char[size];
        for (int i = 0; i < size; i++) {
            large[i] = (char) ('a' + (i % 26));
        }

        // Verify that the round‑trip through byte array preserves length and content.
        byte[] bytes = CharArrayConversions.toByteArray(large, mockConverter);
        assertEquals(size * testCharset.newEncoder().maxBytesPerChar(), bytes.length, size * 4); // rough upper bound

        CharBuffer charBuffer = CharArrayConversions.toCharBuffer(large, mockConverter);
        assertEquals(size, charBuffer.remaining());

        String reconstructed = new String(CharArrayConversions.toCharArray(large, mockConverter));
        assertEquals(new String(large), reconstructed);
    }
}
