package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link StringUtilities#createUtf8String(byte[])}.
 */
public class StringUtilities_createUtf8String_26_SBDTest {

    @Test
    public void testCreateUtf8String() {
        // Normal case: a string containing ASCII, non‑ASCII Latin, and emoji characters.
        String original = "Hello, 世界 🌍";
        byte[] utf8Bytes = original.getBytes(StandardCharsets.UTF_8);
        String roundTrip = StringUtilities.createUtf8String(utf8Bytes);
        assertEquals("UTF‑8 round‑trip conversion failed", original, roundTrip);

        // Edge case: empty byte array should produce an empty string, not null.
        String empty = StringUtilities.createUtf8String(new byte[0]);
        assertEquals("Empty byte array should yield empty string", "", empty);

        // Edge case: null input – the implementation delegates to new String(bytes, "UTF-8")
        // which throws a NullPointerException. Verify that the same exception is propagated.
        try {
            StringUtilities.createUtf8String(null);
            fail("Expected NullPointerException for null input");
        } catch (NullPointerException expected) {
            // expected path
        }
    }
}
