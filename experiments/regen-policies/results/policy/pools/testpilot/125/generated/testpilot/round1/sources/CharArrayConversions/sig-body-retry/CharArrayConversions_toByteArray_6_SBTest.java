package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link CharArrayConversions#toByteArray(Object, Converter)}.
 * The test verifies that the method correctly converts a char array and a String
 * to a UTF‑8 encoded byte array using a real {@link Converter} instance.
 */
public class CharArrayConversions_toByteArray_6_SBTest {

    @Test
    public void testToByteArray() {
        // Arrange – a real Converter from the library (using default options)
        Converter converter = new Converter(new ConverterOptions());

        // 1) Convert a char[] containing "abc"
        char[] chars = new char[] { 'a', 'b', 'c' };
        byte[] resultFromChars = CharArrayConversions.toByteArray(chars, converter);
        byte[] expectedFromChars = "abc".getBytes(StandardCharsets.UTF_8);
        assertArrayEquals("Byte array from char[] should match UTF‑8 bytes of \"abc\"",
                expectedFromChars, resultFromChars);

        // 2) Convert a String containing "hello world"
        String text = "hello world";
        byte[] resultFromString = CharArrayConversions.toByteArray(text, converter);
        byte[] expectedFromString = text.getBytes(StandardCharsets.UTF_8);
        assertArrayEquals("Byte array from String should match UTF‑8 bytes of the string",
                expectedFromString, resultFromString);

        // 3) Convert an empty char[] – should yield an empty byte array
        char[] empty = new char[0];
        byte[] resultEmpty = CharArrayConversions.toByteArray(empty, converter);
        assertEquals("Empty char[] should produce empty byte array", 0, resultEmpty.length);
    }
}
