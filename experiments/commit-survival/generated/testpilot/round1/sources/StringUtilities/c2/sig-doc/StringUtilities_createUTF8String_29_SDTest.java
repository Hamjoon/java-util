package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

public class StringUtilities_createUTF8String_29_SDTest {

    @Test
    public void testCreateUTF8String() {
        // Simple ASCII characters
        byte[] ascii = "Hello".getBytes(StandardCharsets.UTF_8);
        assertEquals("Hello", StringUtilities.createUTF8String(ascii));

        // String containing a multibyte character (é)
        byte[] multibyte = "Café".getBytes(StandardCharsets.UTF_8);
        assertEquals("Café", StringUtilities.createUTF8String(multibyte));

        // String containing a 4‑byte UTF‑8 character (emoji)
        byte[] emoji = "😀".getBytes(StandardCharsets.UTF_8);
        assertEquals("😀", StringUtilities.createUTF8String(emoji));

        // Empty byte array should produce an empty string
        byte[] empty = new byte[0];
        assertEquals("", StringUtilities.createUTF8String(empty));

        // Null argument should result in a NullPointerException
        try {
            StringUtilities.createUTF8String(null);
            fail("Expected NullPointerException when passing null");
        } catch (NullPointerException expected) {
            // Expected exception – test passes
        }
    }
}
