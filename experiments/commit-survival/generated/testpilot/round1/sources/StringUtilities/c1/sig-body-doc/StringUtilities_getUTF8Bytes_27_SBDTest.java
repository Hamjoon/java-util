package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

public class StringUtilities_getUTF8Bytes_27_SBDTest {

    @Test
    public void testGetUTF8Bytes() {
        // Test a simple ASCII string
        String ascii = "Hello, World!";
        byte[] asciiBytes = StringUtilities.getUTF8Bytes(ascii);
        assertNotNull("Resulting byte array should not be null for non‑null input", asciiBytes);
        assertEquals("Byte array length should match UTF‑8 encoded length",
                ascii.getBytes(StandardCharsets.UTF_8).length, asciiBytes.length);
        assertEquals("Decoded string should equal original", ascii,
                new String(asciiBytes, StandardCharsets.UTF_8));

        // Test a string containing multibyte Unicode characters
        String unicode = "Café ☕️ 漢字 🌍";
        byte[] unicodeBytes = StringUtilities.getUTF8Bytes(unicode);
        assertNotNull("Resulting byte array should not be null for Unicode input", unicodeBytes);
        assertEquals("Byte array length should match UTF‑8 encoded length for Unicode string",
                unicode.getBytes(StandardCharsets.UTF_8).length, unicodeBytes.length);
        assertEquals("Decoded Unicode string should equal original", unicode,
                new String(unicodeBytes, StandardCharsets.UTF_8));

        // Test an empty string
        String empty = "";
        byte[] emptyBytes = StringUtilities.getUTF8Bytes(empty);
        assertNotNull("Resulting byte array should not be null for empty string", emptyBytes);
        assertEquals("Empty string should produce zero‑length byte array", 0, emptyBytes.length);
        assertEquals("Decoded empty string should equal original", empty,
                new String(emptyBytes, StandardCharsets.UTF_8));
    }
}
