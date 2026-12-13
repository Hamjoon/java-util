package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

public class StringUtilities_createUTF8String_26_SBDTest {

    @Test
    public void testCreateUTF8String() {
        // 1. null input should return null
        assertNull("Null byte array should produce null string",
                StringUtilities.createUTF8String(null));

        // 2. empty array should return empty string
        assertEquals("Empty byte array should produce empty string",
                "", StringUtilities.createUTF8String(new byte[0]));

        // 3. simple ASCII string round‑trip
        String ascii = "Hello, JUnit!";
        byte[] asciiBytes = ascii.getBytes(StandardCharsets.UTF_8);
        assertEquals("ASCII round‑trip failed",
                ascii, StringUtilities.createUTF8String(asciiBytes));

        // 4. Unicode characters round‑trip
        String unicode = "こんにちは世界 🌍";
        byte[] unicodeBytes = unicode.getBytes(StandardCharsets.UTF_8);
        assertEquals("Unicode round‑trip failed",
                unicode, StringUtilities.createUTF8String(unicodeBytes));

        // 5. Invalid UTF‑8 sequence should be replaced by the Unicode replacement character (U+FFFD)
        // The malformed sequence 0xC3 0x28 results in a replacement character followed by the '(' character.
        byte[] invalid = new byte[] { (byte)0xC3, (byte)0x28 }; // malformed 2‑byte sequence
        String result = StringUtilities.createUTF8String(invalid);
        // The result should contain a replacement character and then the '(' character.
        assertEquals("Invalid UTF‑8 should decode to a replacement character followed by '('",
                "\uFFFD(", result);
    }
}
