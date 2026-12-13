package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link StringUtilities#getUTF8Bytes(String)}.
 */
public class StringUtilities_getUTF8Bytes_27_SDTest {

    @Test
    public void testGetUTF8Bytes() {
        // 1. Simple ASCII string
        String ascii = "Hello, World!";
        byte[] expectedAscii = ascii.getBytes(StandardCharsets.UTF_8);
        byte[] actualAscii = StringUtilities.getUTF8Bytes(ascii);
        assertArrayEquals("ASCII string should be encoded correctly", expectedAscii, actualAscii);

        // 2. String containing multi‑byte Unicode characters (accented letters, emoji, symbols)
        String unicode = "Café ☕️ 🚀";
        byte[] expectedUnicode = unicode.getBytes(StandardCharsets.UTF_8);
        byte[] actualUnicode = StringUtilities.getUTF8Bytes(unicode);
        assertArrayEquals("Unicode string should be encoded correctly", expectedUnicode, actualUnicode);

        // 3. Empty string
        String empty = "";
        byte[] expectedEmpty = empty.getBytes(StandardCharsets.UTF_8);
        byte[] actualEmpty = StringUtilities.getUTF8Bytes(empty);
        assertArrayEquals("Empty string should return an empty byte array", expectedEmpty, actualEmpty);

        // 4. Null input – the contract of getUTF8Bytes is undefined for null,
        //    but the typical implementation throws NullPointerException.
        try {
            StringUtilities.getUTF8Bytes(null);
            fail("Expected NullPointerException when input is null");
        } catch (NullPointerException expected) {
            // Expected behavior
        }
    }
}
