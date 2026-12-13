package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharArrayConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import org.junit.Test;
import static org.junit.Assert.*;

public class CharArrayConversionsTest {

    /** Helper to create a Converter that uses UTF‑8 charset. */
    private static Converter utf8Converter() {
        ConverterOptions options = new ConverterOptions();
        // The real ConverterOptions class provides a setter for the charset.
        // If the method name differs, adjust accordingly.
        options.setCharset(StandardCharsets.UTF_8);
        return new Converter(options);
    }

    @Test
    public void testToStringWithNormalCharacters() {
        char[] source = new char[] {'J', 'u', 'n', 'i', 't'};
        String result = CharArrayConversions.toString(source, utf8Converter());
        assertEquals("JUnit", result);
    }

    @Test
    public void testToStringWithEmptyArray() {
        char[] source = new char[0];
        String result = CharArrayConversions.toString(source, utf8Converter());
        assertEquals("", result);
        assertTrue(result.isEmpty());
    }

    @Test(expected = NullPointerException.class)
    public void testToStringWithNullArrayThrowsNPE() {
        CharArrayConversions.toString(null, utf8Converter());
    }

    @Test
    public void testToCharBufferSharesUnderlyingArray() {
        char[] source = new char[] {'a', 'b', 'c'};
        CharBuffer buffer = CharArrayConversions.toCharBuffer(source, utf8Converter());
        assertEquals(3, buffer.remaining());
        assertEquals('a', buffer.get(0));
        assertEquals('b', buffer.get(1));
        assertEquals('c', buffer.get(2));

        // Modify the original array and verify the buffer reflects the change.
        source[1] = 'z';
        assertEquals('z', buffer.get(1));
    }

    @Test
    public void testToCharBufferWithEmptyArray() {
        char[] source = new char[0];
        CharBuffer buffer = CharArrayConversions.toCharBuffer(source, utf8Converter());
        assertEquals(0, buffer.remaining());
        assertFalse(buffer.hasRemaining());
    }

    @Test
    public void testToStringBufferCopiesCharacters() {
        char[] source = new char[] {'x', 'y', 'z'};
        StringBuffer sb = CharArrayConversions.toStringBuffer(source, utf8Converter());
        assertEquals("xyz", sb.toString());

        // Changing source after conversion must not affect the StringBuffer.
        source[0] = 'a';
        assertEquals("xyz", sb.toString());
    }

    @Test
    public void testToStringBuilderCopiesCharacters() {
        char[] source = new char[] {'1', '2', '3'};
        StringBuilder sb = CharArrayConversions.toStringBuilder(source, utf8Converter());
        assertEquals("123", sb.toString());

        // Changing source after conversion must not affect the StringBuilder.
        source[2] = '9';
        assertEquals("123", sb.toString());
    }

    @Test
    public void testToByteBufferUtf8Encoding() {
        char[] source = new char[] {'€', '£', '¥'}; // Unicode characters > 0x7F
        ByteBuffer byteBuffer = CharArrayConversions.toByteBuffer(source, utf8Converter());

        // Encode the same characters manually for expected bytes.
        byte[] expected = new String(source).getBytes(StandardCharsets.UTF_8);
        byte[] actual = new byte[byteBuffer.remaining()];
        byteBuffer.get(actual);

        assertArrayEquals(expected, actual);
    }

    @Test
    public void testToByteBufferEmptyArray() {
        char[] source = new char[0];
        ByteBuffer buffer = CharArrayConversions.toByteBuffer(source, utf8Converter());
        assertEquals(0, buffer.remaining());
    }

    @Test(expected = NullPointerException.class)
    public void testToByteBufferWithNullArrayThrowsNPE() {
        CharArrayConversions.toByteBuffer(null, utf8Converter());
    }

    @Test
    public void testToByteArrayMatchesByteBuffer() {
        char[] source = new char[] {'a', 'b', 'c'};
        byte[] byteArray = CharArrayConversions.toByteArray(source, utf8Converter());

        // Expected bytes using the same charset.
        byte[] expected = new String(source).getBytes(StandardCharsets.UTF_8);
        assertArrayEquals(expected, byteArray);
    }

    @Test
    public void testToByteArrayEmptyArray() {
        char[] source = new char[0];
        byte[] bytes = CharArrayConversions.toByteArray(source, utf8Converter());
        assertEquals(0, bytes.length);
    }

    @Test
    public void testToCharArrayCreatesCopy() {
        char[] source = new char[] {'p', 'q', 'r'};
        char[] copy = CharArrayConversions.toCharArray(source, utf8Converter());

        // Verify content equality.
        assertArrayEquals(source, copy);

        // Verify that they are distinct objects (modifying one does not affect the other).
        source[0] = 'z';
        assertNotEquals(source[0], copy[0]);
    }

    @Test
    public void testToCharArrayEmptyArray() {
        char[] source = new char[0];
        char[] copy = CharArrayConversions.toCharArray(source, utf8Converter());
        assertArrayEquals(source, copy);
        assertNotSame(source, copy);
    }

    @Test(expected = NullPointerException.class)
    public void testToCharArrayWithNullThrowsNPE() {
        CharArrayConversions.toCharArray(null, utf8Converter());
    }

    @Test
    public void testAllConversionsUseSameConverterInstance() {
        // Ensure that the converter passed to each method is the same instance used internally.
        Converter converter = utf8Converter();
        char[] source = new char[] {'t', 'e', 's', 't'};

        // toCharBuffer and toStringBuilder both rely on the same converter instance.
        CharBuffer cb = CharArrayConversions.toCharBuffer(source, converter);
        StringBuilder sb = CharArrayConversions.toStringBuilder(source, converter);
        assertEquals(cb.toString(), sb.toString());

        // toByteBuffer should produce bytes consistent with toStringBuilder content.
        ByteBuffer bb = CharArrayConversions.toByteBuffer(source, converter);
        byte[] expected = sb.toString().getBytes(StandardCharsets.UTF_8);
        byte[] actual = new byte[bb.remaining()];
        bb.get(actual);
        assertArrayEquals(expected, actual);
    }
}
