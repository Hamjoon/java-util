package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link StringUtilities#createUTF8String(byte[])}.
 */
public class StringUtilities_createUTF8String_29_SBDTest {

    @Test
    public void testCreateUTF8String() {
        // 1. Normal UTF‑8 string containing ASCII, non‑ASCII and emoji characters
        String original = "Hello, 世界 🌍";
        byte[] utf8Bytes = original.getBytes(StandardCharsets.UTF_8);
        String fromMethod = StringUtilities.createUTF8String(utf8Bytes);
        assertEquals("The decoded string should match the original", original, fromMethod);

        // 2. Empty byte array should yield an empty string
        assertEquals("Empty byte array must produce empty string",
                "", StringUtilities.createUTF8String(new byte[0]));

        // 3. Null argument should result in a NullPointerException (consistent with String constructor behaviour)
        try {
            StringUtilities.createUTF8String(null);
            fail("Expected NullPointerException when passing null byte array");
        } catch (NullPointerException expected) {
            // Expected exception – test passes
        }
    }
}
