package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link StringUtilities#createUTF8String(byte[])}.
 */
public class StringUtilities_createUTF8String_29_SBTest {

    @Test
    public void testCreateUTF8String() {
        // Simple ASCII string
        byte[] asciiBytes = "Hello World".getBytes(StandardCharsets.UTF_8);
        assertEquals("Hello World", StringUtilities.createUTF8String(asciiBytes));

        // String containing multibyte UTF‑8 characters
        String unicode = "Café 漢字 🚀";
        byte[] unicodeBytes = unicode.getBytes(StandardCharsets.UTF_8);
        assertEquals(unicode, StringUtilities.createUTF8String(unicodeBytes));

        // Empty byte array should yield an empty string
        assertEquals("", StringUtilities.createUTF8String(new byte[0]));

        // Null argument should throw NullPointerException (as per the underlying implementation)
        try {
            StringUtilities.createUTF8String(null);
            fail("Expected NullPointerException when passing null byte array");
        } catch (NullPointerException expected) {
            // test passes
        }
    }
}
