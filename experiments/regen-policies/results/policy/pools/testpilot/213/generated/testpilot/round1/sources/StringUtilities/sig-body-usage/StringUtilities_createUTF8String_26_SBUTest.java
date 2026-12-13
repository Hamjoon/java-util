package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class StringUtilities_createUTF8String_26_SBUTest {

    @Test
    public void testCreateUTF8String() {
        // 1. Null input should return null
        assertNull("Null byte array should produce null string", StringUtilities.createUTF8String(null));

        // 2. Valid UTF‑8 bytes should round‑trip correctly
        String original = "Hello, 世界 🌍";
        byte[] utf8Bytes = StringUtilities.getUTF8Bytes(original);
        String roundTrip = StringUtilities.createUTF8String(utf8Bytes);
        assertEquals("Round‑trip UTF‑8 conversion failed", original, roundTrip);

        // 3. Malformed UTF‑8 sequence should be replaced with the Unicode replacement character (U+FFFD)
        byte[] malformed = new byte[] {(byte) 0xC3, (byte) 0x28}; // invalid 2‑byte sequence
        String decoded = StringUtilities.createUTF8String(malformed);
        assertThat("Malformed UTF‑8 should contain replacement character",
                decoded, Matchers.containsString("\uFFFD"));
    }
}
