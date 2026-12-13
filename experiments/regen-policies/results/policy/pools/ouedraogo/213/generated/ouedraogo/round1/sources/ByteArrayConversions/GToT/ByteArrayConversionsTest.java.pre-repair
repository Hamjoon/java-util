package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;

import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class ByteArrayConversionsTest {

    /** Helper to create a Converter that uses UTF‑8 (the default charset most often used). */
    private static Converter createUtf8Converter() {
        // The library provides a public constructor Converter(ConverterOptions).
        // ConverterOptions has a default constructor and, by default, uses UTF‑8.
        return new Converter(new ConverterOptions());
    }

    /* -------------------------------------------------
       1. toString(Object, Converter)
       ------------------------------------------------- */

    @Test
    public void toString_nullByteArray_returnsEmptyString() {
        Converter converter = createUtf8Converter();
        String result = ByteArrayConversions.toString(null, converter);
        assertEquals(StringUtilities.EMPTY, result);
    }

    @Test
    public void toString_emptyByteArray_returnsEmptyString() {
        Converter converter = createUtf8Converter();
        byte[] bytes = new byte[0];
        String result = ByteArrayConversions.toString(bytes, converter);
        assertEquals("", result);
    }

    @Test
    public void toString_asciiBytes_returnsCorrectString() {
        Converter converter = createUtf8Converter();
        byte[] bytes = "Hello World".getBytes(StandardCharsets.UTF_8);
        String result = ByteArrayConversions.toString(bytes, converter);
        assertEquals("Hello World", result);
    }

    @Test
    public void toString_utf8MultiByteCharacters_returnsCorrectString() {
        Converter converter = createUtf8Converter();
        // String containing characters that need more than one byte in UTF‑8
        String original = "Café 🌟";
        byte[] bytes = original.getBytes(StandardCharsets.UTF_8);
        String result = ByteArrayConversions.toString(bytes, converter);
        assertEquals(original, result);
    }

    /* -------------------------------------------------
       2. toByteBuffer(Object, Converter)
       ------------------------------------------------- */

    @Test
    public void toByteBuffer_validByteArray_wrapsCorrectly() {
        Converter converter = createUtf8Converter();
        byte[] bytes = {1, 2, 3, 4, 5};
        ByteBuffer buffer = ByteArrayConversions.toByteBuffer(bytes, converter);
        assertNotNull(buffer);
        assertEquals(bytes.length, buffer.remaining());
        // Verify content
        for (byte b : bytes) {
            assertEquals(b, buffer.get());
        }
    }

    @Test(expected = NullPointerException.class)
    public void toByteBuffer_nullByteArray_throwsNPE() {
        Converter converter = createUtf8Converter();
        ByteArrayConversions.toByteBuffer(null, converter);
    }

    /* -------------------------------------------------
       3. toCharBuffer(Object, Converter)
       ------------------------------------------------- */

    @Test
    public void toCharBuffer_validByteArray_returnsCorrectCharBuffer() {
        Converter converter = createUtf8Converter();
        String original = "JUnit";
        byte[] bytes = original.getBytes(StandardCharsets.UTF_8);
        CharBuffer charBuffer = ByteArrayConversions.toCharBuffer(bytes, converter);
        assertNotNull(charBuffer);
        assertEquals(original, charBuffer.toString());
    }

    @Test
    public void toCharBuffer_nullByteArray_returnsEmptyCharBuffer() {
        Converter converter = createUtf8Converter();
        CharBuffer charBuffer = ByteArrayConversions.toCharBuffer(null, converter);
        assertNotNull(charBuffer);
        assertEquals("", charBuffer.toString());
    }

    /* -------------------------------------------------
       4. toCharArray(Object, Converter)
       ------------------------------------------------- */

    @Test
    public void toCharArray_validByteArray_returnsCorrectCharArray() {
        Converter converter = createUtf8Converter();
        String original = "charArray";
        byte[] bytes = original.getBytes(StandardCharsets.UTF_8);
        char[] chars = ByteArrayConversions.toCharArray(bytes, converter);
        assertArrayEquals(original.toCharArray(), chars);
    }

    @Test
    public void toCharArray_nullByteArray_returnsEmptyCharArray() {
        Converter converter = createUtf8Converter();
        char[] chars = ByteArrayConversions.toCharArray(null, converter);
        assertNotNull(chars);
        assertEquals(0, chars.length);
    }

    /* -------------------------------------------------
       5. toStringBuffer(Object, Converter)
       ------------------------------------------------- */

    @Test
    public void toStringBuffer_validByteArray_returnsCorrectStringBuffer() {
        Converter converter = createUtf8Converter();
        String original = "StringBufferTest";
        byte[] bytes = original.getBytes(StandardCharsets.UTF_8);
        StringBuffer sb = ByteArrayConversions.toStringBuffer(bytes, converter);
        assertNotNull(sb);
        assertEquals(original, sb.toString());
    }

    @Test
    public void toStringBuffer_nullByteArray_returnsEmptyStringBuffer() {
        Converter converter = createUtf8Converter();
        StringBuffer sb = ByteArrayConversions.toStringBuffer(null, converter);
        assertNotNull(sb);
        assertEquals("", sb.toString());
    }

    /* -------------------------------------------------
       6. toStringBuilder(Object, Converter)
       ------------------------------------------------- */

    @Test
    public void toStringBuilder_validByteArray_returnsCorrectStringBuilder() {
        Converter converter = createUtf8Converter();
        String original = "StringBuilderTest";
        byte[] bytes = original.getBytes(StandardCharsets.UTF_8);
        StringBuilder sb = ByteArrayConversions.toStringBuilder(bytes, converter);
        assertNotNull(sb);
        assertEquals(original, sb.toString());
    }

    @Test
    public void toStringBuilder_nullByteArray_returnsEmptyStringBuilder() {
        Converter converter = createUtf8Converter();
        StringBuilder sb = ByteArrayConversions.toStringBuilder(null, converter);
        assertNotNull(sb);
        assertEquals("", sb.toString());
    }

    /* -------------------------------------------------
       Edge‑case: very large byte array (performance / overflow check)
       ------------------------------------------------- */

    @Test
    public void toString_largeByteArray_returnsCorrectString() {
        Converter converter = createUtf8Converter();
        // Create a 1‑MB array filled with the letter 'a'
        int size = 1024 * 1024;
        byte[] bytes = new byte[size];
        for (int i = 0; i < size; i++) {
            bytes[i] = 'a';
        }
        String result = ByteArrayConversions.toString(bytes, converter);
        assertEquals(size, result.length());
        assertTrue(result.chars().allMatch(ch -> ch == 'a'));
    }
}
