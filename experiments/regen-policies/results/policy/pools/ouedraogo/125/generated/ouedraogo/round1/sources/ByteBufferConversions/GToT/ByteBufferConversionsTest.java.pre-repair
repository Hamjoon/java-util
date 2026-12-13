package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

import static com.cedarsoftware.util.ArrayUtilities.EMPTY_BYTE_ARRAY;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ByteBufferConversionsTest {

    /** Helper that creates a mock Converter whose options return the supplied charset. */
    private Converter mockConverter(Charset charset) {
        Converter converter = mock(Converter.class);
        ConverterOptions options = mock(ConverterOptions.class);
        when(converter.getOptions()).thenReturn(options);
        when(options.getCharset()).thenReturn(charset);
        return converter;
    }

    // -------------------------------------------------------------------------
    // 1. toByteBuffer(Object, Converter)
    // -------------------------------------------------------------------------
    @Test
    public void testToByteBuffer_basic() {
        ByteBuffer original = ByteBuffer.wrap(new byte[]{10, 20, 30});
        Converter converter = mockConverter(StandardCharsets.UTF_8);

        ByteBuffer result = ByteBufferConversions.toByteBuffer(original, converter);

        // The method must return a read‑only view of the original buffer
        assertTrue("Resulting buffer should be read‑only", result.isReadOnly());

        // Content must be identical
        byte[] expected = new byte[original.remaining()];
        original.get(expected);
        original.rewind(); // reset position for further checks

        byte[] actual = new byte[result.remaining()];
        result.get(actual);
        assertArrayEquals("Byte content must be preserved", expected, actual);
    }

    @Test(expected = NullPointerException.class)
    public void testToByteBuffer_nullInput() {
        Converter converter = mockConverter(StandardCharsets.UTF_8);
        ByteBufferConversions.toByteBuffer(null, converter);
    }

    // -------------------------------------------------------------------------
    // 2. toCharBuffer(Object, Converter)
    // -------------------------------------------------------------------------
    @Test
    public void testToCharBuffer_basic() {
        String text = "Hello, 世界";
        byte[] bytes = text.getBytes(StandardCharsets.UTF_8);
        ByteBuffer buffer = ByteBuffer.wrap(bytes);
        Converter converter = mockConverter(StandardCharsets.UTF_8);

        CharBuffer charBuffer = ByteBufferConversions.toCharBuffer(buffer, converter);
        assertEquals("Decoded characters must match original string", text, charBuffer.toString());
    }

    @Test(expected = NullPointerException.class)
    public void testToCharBuffer_nullInput() {
        Converter converter = mockConverter(StandardCharsets.UTF_8);
        ByteBufferConversions.toCharBuffer(null, converter);
    }

    // -------------------------------------------------------------------------
    // 3. toByteArray(Object, Converter)
    // -------------------------------------------------------------------------
    @Test
    public void testToByteArray_normal() {
        byte[] data = {5, 4, 3, 2, 1};
        ByteBuffer buffer = ByteBuffer.wrap(data);
        Converter converter = mockConverter(StandardCharsets.UTF_8);

        byte[] result = ByteBufferConversions.toByteArray(buffer, converter);
        assertArrayEquals("Byte array should be identical to buffer contents", data, result);
    }

    @Test
    public void testToByteArray_emptyBuffer() {
        ByteBuffer empty = ByteBuffer.allocate(0);
        Converter converter = mockConverter(StandardCharsets.UTF_8);

        byte[] result = ByteBufferConversions.toByteArray(empty, converter);
        assertSame("Empty buffer must return EMPTY_BYTE_ARRAY constant", EMPTY_BYTE_ARRAY, result);
    }

    @Test(expected = NullPointerException.class)
    public void testToByteArray_nullInput() {
        Converter converter = mockConverter(StandardCharsets.UTF_8);
        ByteBufferConversions.toByteArray(null, converter);
    }

    // -------------------------------------------------------------------------
    // 4. toString(Object, Converter)
    // -------------------------------------------------------------------------
    @Test
    public void testToString_basic() {
        String original = "JUnit‑Test";
        ByteBuffer buffer = ByteBuffer.wrap(original.getBytes(StandardCharsets.UTF_8));
        Converter converter = mockConverter(StandardCharsets.UTF_8);

        String result = ByteBufferConversions.toString(buffer, converter);
        assertEquals("String conversion must match original", original, result);
    }

    @Test(expected = NullPointerException.class)
    public void testToString_nullInput() {
        Converter converter = mockConverter(StandardCharsets.UTF_8);
        ByteBufferConversions.toString(null, converter);
    }

    // -------------------------------------------------------------------------
    // 5. toCharArray(Object, Converter)
    // -------------------------------------------------------------------------
    @Test
    public void testToCharArray_basic() {
        String text = "CharArray";
        ByteBuffer buffer = ByteBuffer.wrap(text.getBytes(StandardCharsets.UTF_8));
        Converter converter = mockConverter(StandardCharsets.UTF_8);

        char[] result = ByteBufferConversions.toCharArray(buffer, converter);
        assertArrayEquals("Char array must represent the original text",
                text.toCharArray(), result);
    }

    @Test(expected = NullPointerException.class)
    public void testToCharArray_nullInput() {
        Converter converter = mockConverter(StandardCharsets.UTF_8);
        ByteBufferConversions.toCharArray(null, converter);
    }

    // -------------------------------------------------------------------------
    // 6. toStringBuffer(Object, Converter)
    // -------------------------------------------------------------------------
    @Test
    public void testToStringBuffer_basic() {
        String text = "StringBufferTest";
        ByteBuffer buffer = ByteBuffer.wrap(text.getBytes(StandardCharsets.UTF_8));
        Converter converter = mockConverter(StandardCharsets.UTF_8);

        StringBuffer sb = ByteBufferConversions.toStringBuffer(buffer, converter);
        assertEquals("StringBuffer content must match original", text, sb.toString());
    }

    @Test(expected = NullPointerException.class)
    public void testToStringBuffer_nullInput() {
        Converter converter = mockConverter(StandardCharsets.UTF_8);
        ByteBufferConversions.toStringBuffer(null, converter);
    }

    // -------------------------------------------------------------------------
    // 7. toStringBuilder(Object, Converter)
    // -------------------------------------------------------------------------
    @Test
    public void testToStringBuilder_basic() {
        String text = "StringBuilderTest";
        ByteBuffer buffer = ByteBuffer.wrap(text.getBytes(StandardCharsets.UTF_8));
        Converter converter = mockConverter(StandardCharsets.UTF_8);

        StringBuilder sb = ByteBufferConversions.toStringBuilder(buffer, converter);
        assertEquals("StringBuilder content must match original", text, sb.toString());
    }

    @Test(expected = NullPointerException.class)
    public void testToStringBuilder_nullInput() {
        Converter converter = mockConverter(StandardCharsets.UTF_8);
        ByteBufferConversions.toStringBuilder(null, converter);
    }

    // -------------------------------------------------------------------------
    // Helper method for array comparison of char[]
    private static void assertArrayEquals(String message, char[] expected, char[] actual) {
        assertEquals(message + " (different lengths)", expected.length, actual.length);
        for (int i = 0; i < expected.length; i++) {
            assertEquals(message + " (different element at index " + i + ")", expected[i], actual[i]);
        }
    }
}
