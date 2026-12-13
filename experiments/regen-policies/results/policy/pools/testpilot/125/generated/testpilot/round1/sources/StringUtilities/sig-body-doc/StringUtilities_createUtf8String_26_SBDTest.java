package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

public class StringUtilities_createUtf8String_26_SBDTest {

    @Test
    public void testCreateUtf8String() {
        // Normal UTF‑8 string with ASCII, non‑ASCII and emoji characters
        String original = "Hello, 世界 🌍";
        byte[] utf8Bytes = original.getBytes(StandardCharsets.UTF_8);
        String decoded = StringUtilities.createUtf8String(utf8Bytes);
        assertEquals("Decoded string should match the original", original, decoded);

        // Empty byte array should produce an empty string
        assertEquals("Empty byte array should yield empty string",
                     "", StringUtilities.createUtf8String(new byte[0]));

        // Null argument should throw NullPointerException (consistent with String constructor behavior)
        try {
            StringUtilities.createUtf8String(null);
            fail("Expected NullPointerException when passing null byte array");
        } catch (NullPointerException expected) {
            // Expected exception – test passes
        }
    }
}
