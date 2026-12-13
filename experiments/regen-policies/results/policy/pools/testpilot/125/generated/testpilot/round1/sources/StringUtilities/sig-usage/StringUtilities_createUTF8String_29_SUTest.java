package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_createUTF8String_29_SUTest {

    @Test
    public void testCreateUTF8String() {
        // Test a typical string containing ASCII, non‑ASCII, and emoji characters
        String original = "Hello, 世界 🌍!";
        byte[] utf8Bytes = StringUtilities.getUTF8Bytes(original);
        String roundTrip = StringUtilities.createUTF8String(utf8Bytes);
        assertEquals("Round‑trip conversion should preserve the original string", original, roundTrip);

        // Test an empty byte array – should yield an empty string
        byte[] empty = new byte[0];
        assertEquals("Empty byte array should produce empty string", "", StringUtilities.createUTF8String(empty));

        // Test null input – the method is expected to throw NullPointerException
        try {
            StringUtilities.createUTF8String(null);
            fail("Expected NullPointerException when passing null byte array");
        } catch (NullPointerException expected) {
            // Expected exception – test passes
        }
    }
}
