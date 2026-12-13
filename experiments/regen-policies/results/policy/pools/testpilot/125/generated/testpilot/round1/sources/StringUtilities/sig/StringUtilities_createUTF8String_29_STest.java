package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

public class StringUtilities_createUTF8String_29_STest {

    @Test
    public void testCreateUTF8String() {
        // Test with a regular ASCII string
        String ascii = "The quick brown fox jumps over the lazy dog.";
        byte[] asciiBytes = ascii.getBytes(StandardCharsets.UTF_8);
        String asciiResult = StringUtilities.createUTF8String(asciiBytes);
        assertEquals("ASCII conversion failed", ascii, asciiResult);

        // Test with Unicode characters (multibyte UTF‑8)
        String unicode = "Hello, 世界 🌍!";
        byte[] unicodeBytes = unicode.getBytes(StandardCharsets.UTF_8);
        String unicodeResult = StringUtilities.createUTF8String(unicodeBytes);
        assertEquals("Unicode conversion failed", unicode, unicodeResult);

        // Test with an empty byte array
        byte[] empty = new byte[0];
        String emptyResult = StringUtilities.createUTF8String(empty);
        assertEquals("Empty array should produce empty string", "", emptyResult);
    }
}
