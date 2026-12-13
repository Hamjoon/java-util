package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_createUTF8String_29_SBUTest {

    @Test
    public void testCreateUTF8String() {
        // Simple ASCII string
        String ascii = "The quick brown fox jumps over the lazy dog.";
        byte[] asciiBytes = StringUtilities.getUTF8Bytes(ascii);
        String asciiResult = StringUtilities.createUTF8String(asciiBytes);
        assertEquals("ASCII round‑trip failed", ascii, asciiResult);

        // String containing multibyte UTF‑8 characters
        String unicode = "Café ☕️ 漢字 🌍";
        byte[] unicodeBytes = StringUtilities.getUTF8Bytes(unicode);
        String unicodeResult = StringUtilities.createUTF8String(unicodeBytes);
        assertEquals("Unicode round‑trip failed", unicode, unicodeResult);

        // Empty string
        String empty = "";
        byte[] emptyBytes = StringUtilities.getUTF8Bytes(empty);
        String emptyResult = StringUtilities.createUTF8String(emptyBytes);
        assertEquals("Empty string round‑trip failed", empty, emptyResult);
    }
}
