package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link StringUtilities#createUTF8String(byte[])}.
 */
public class StringUtilities_createUTF8String_29_SDTest {

    @Test
    public void testCreateUTF8String() {
        // Test with a regular ASCII string
        String ascii = "Hello, World!";
        byte[] asciiBytes = ascii.getBytes(StandardCharsets.UTF_8);
        assertEquals("ASCII conversion failed", ascii, StringUtilities.createUTF8String(asciiBytes));

        // Test with a string containing multibyte UTF‑8 characters
        String unicode = "Café ☕ 漢字";
        byte[] unicodeBytes = unicode.getBytes(StandardCharsets.UTF_8);
        assertEquals("Unicode conversion failed", unicode, StringUtilities.createUTF8String(unicodeBytes));

        // Test with an empty byte array
        byte[] empty = new byte[0];
        assertEquals("Empty array conversion failed", "", StringUtilities.createUTF8String(empty));
    }
}
