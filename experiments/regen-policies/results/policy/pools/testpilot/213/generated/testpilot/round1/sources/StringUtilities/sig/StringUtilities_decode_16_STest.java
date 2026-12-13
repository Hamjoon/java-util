package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_decode_16_STest {

    @Test
    public void testDecode() {
        // Normal hex string (uppercase)
        String hexUpper = "48656C6C6F"; // "Hello"
        byte[] expected = new byte[] {0x48, 0x65, 0x6C, 0x6C, 0x6F};
        assertArrayEquals("Upper‑case hex should decode to correct bytes", expected,
                StringUtilities.decode(hexUpper));

        // Normal hex string (lowercase) – should be case‑insensitive
        String hexLower = "48656c6c6f";
        assertArrayEquals("Lower‑case hex should decode to same bytes", expected,
                StringUtilities.decode(hexLower));

        // Empty string – should return an empty array, not null
        assertArrayEquals("Empty string should decode to empty byte array",
                new byte[0], StringUtilities.decode(""));

        // Odd length string – should be considered malformed and throw IllegalArgumentException
        try {
            StringUtilities.decode("ABC");
            fail("Expected IllegalArgumentException for odd‑length hex string");
        } catch (IllegalArgumentException ignored) {
            // Expected path
        }

        // Non‑hex characters – should also throw IllegalArgumentException
        try {
            StringUtilities.decode("ZZ");
            fail("Expected IllegalArgumentException for non‑hex characters");
        } catch (IllegalArgumentException ignored) {
            // Expected path
        }
    }
}
