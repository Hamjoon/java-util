package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

public class StringUtilities_createUTF8String_29_SBDTest {

    @Test
    public void testCreateUTF8String() {
        // Test a typical UTF‑8 string containing ASCII, non‑ASCII and emoji characters
        String original = "Hello, 世界 🌍";
        byte[] utf8Bytes = original.getBytes(StandardCharsets.UTF_8);
        String decoded = StringUtilities.createUTF8String(utf8Bytes);
        assertEquals("Decoded string should match the original", original, decoded);

        // Test an empty byte array – should produce an empty string
        byte[] empty = new byte[0];
        assertEquals("Empty byte array should yield empty string", "", StringUtilities.createUTF8String(empty));

        // Test null input – the implementation is expected to throw NullPointerException
        try {
            StringUtilities.createUTF8String(null);
            fail("Expected NullPointerException when passing null");
        } catch (NullPointerException expected) {
            // Expected exception – test passes
        }
    }
}
