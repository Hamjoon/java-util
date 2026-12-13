package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_createUTF8String_29_SBDUTest {

    @Test
    public void testCreateUTF8String() {
        // 1. Normal string containing ASCII and multibyte Unicode characters
        String original = "Hello, 世界 🌍";
        byte[] utf8Bytes = StringUtilities.getUTF8Bytes(original);
        String roundTrip = StringUtilities.createUTF8String(utf8Bytes);
        assertEquals("UTF‑8 round‑trip should reproduce the original string", original, roundTrip);

        // 2. Empty byte array should produce an empty string
        byte[] empty = new byte[0];
        assertEquals("Empty byte array must yield empty string", "", StringUtilities.createUTF8String(empty));

        // 3. Null input should throw NullPointerException (consistent with String constructor behavior)
        try {
            StringUtilities.createUTF8String(null);
            fail("Expected NullPointerException when passing null byte array");
        } catch (NullPointerException expected) {
            // Expected exception – test passes
        }
    }
}
