package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

public class StringUtilities_createUTF8String_29_SDTest {

    @Test
    public void testCreateUTF8String() {
        // 1. Typical UTF‑8 string (ASCII + multibyte characters)
        String original = "Hello, 世界 🌍";
        byte[] utf8Bytes = original.getBytes(StandardCharsets.UTF_8);
        String roundTrip = StringUtilities.createUTF8String(utf8Bytes);
        assertEquals("UTF‑8 round‑trip should preserve the original string", original, roundTrip);

        // 2. Empty byte array should produce an empty string
        assertEquals("Empty byte array must yield empty string", "", StringUtilities.createUTF8String(new byte[0]));

        // 3. Null input should result in a NullPointerException
        try {
            StringUtilities.createUTF8String(null);
            fail("Expected NullPointerException when passing null byte array");
        } catch (NullPointerException expected) {
            // Expected exception – test passes
        }
    }
}
