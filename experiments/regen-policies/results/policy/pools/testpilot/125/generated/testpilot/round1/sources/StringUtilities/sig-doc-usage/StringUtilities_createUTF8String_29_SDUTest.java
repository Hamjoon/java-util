package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_createUTF8String_29_SDUTest {

    @Test
    public void testCreateUTF8String() {
        // Simple ASCII string
        String ascii = "Hello, World!";
        byte[] asciiBytes = StringUtilities.getUTF8Bytes(ascii);
        String asciiResult = StringUtilities.createUTF8String(asciiBytes);
        assertEquals("ASCII round‑trip failed", ascii, asciiResult);

        // String containing multi‑byte UTF‑8 characters
        String unicode = "こんにちは世界 🌍";
        byte[] unicodeBytes = StringUtilities.getUTF8Bytes(unicode);
        String unicodeResult = StringUtilities.createUTF8String(unicodeBytes);
        assertEquals("Unicode round‑trip failed", unicode, unicodeResult);

        // Empty byte array should produce an empty string
        byte[] empty = new byte[0];
        assertEquals("Empty byte array should yield empty string", "", StringUtilities.createUTF8String(empty));

        // Null input should throw NullPointerException (consistent with typical JDK behavior)
        try {
            StringUtilities.createUTF8String(null);
            fail("Expected NullPointerException when passing null");
        } catch (NullPointerException expected) {
            // Expected exception – test passes
        }
    }
}
