package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link StringUtilities#getUTF8Bytes(String)}.
 */
public class StringUtilities_getUTF8Bytes_27_STest {

    @Test
    public void testGetUTF8Bytes() {
        // 1. Normal ASCII string
        String ascii = "The quick brown fox jumps over the lazy dog.";
        byte[] expectedAscii = ascii.getBytes(StandardCharsets.UTF_8);
        byte[] actualAscii = StringUtilities.getUTF8Bytes(ascii);
        assertArrayEquals("UTF‑8 bytes for an ASCII string should match", expectedAscii, actualAscii);

        // 2. String containing multibyte Unicode characters
        String mixed = "Hello, 世界 🌍!";
        byte[] expectedMixed = mixed.getBytes(StandardCharsets.UTF_8);
        byte[] actualMixed = StringUtilities.getUTF8Bytes(mixed);
        assertArrayEquals("UTF‑8 bytes for a mixed Unicode string should match", expectedMixed, actualMixed);

        // 3. Empty string
        String empty = "";
        byte[] expectedEmpty = empty.getBytes(StandardCharsets.UTF_8);
        byte[] actualEmpty = StringUtilities.getUTF8Bytes(empty);
        assertArrayEquals("UTF‑8 bytes for an empty string should be an empty array", expectedEmpty, actualEmpty);

        // 4. Null input – the contract of the method is to return null for a null argument
        assertNull("UTF‑8 bytes for a null string should be null", StringUtilities.getUTF8Bytes(null));
    }
}
