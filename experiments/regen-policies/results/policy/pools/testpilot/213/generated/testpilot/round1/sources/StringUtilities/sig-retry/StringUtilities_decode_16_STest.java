package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_decode_16_STest {

    @Test
    public void testDecode() {
        // Normal hex string (uppercase)
        String hexUpper = "48656C6F"; // "Hell"
        byte[] expectedUpper = new byte[] {0x48, 0x65, 0x6C, 0x6F};
        assertArrayEquals("Upper‑case hex should decode to correct bytes", expectedUpper,
                StringUtilities.decode(hexUpper));

        // Normal hex string (lowercase) – should be case‑insensitive
        String hexLower = "48656c6f";
        assertArrayEquals("Lower‑case hex should decode to same bytes", expectedUpper,
                StringUtilities.decode(hexLower));

        // Empty string – should return an empty array, not null
        assertArrayEquals("Empty string should decode to empty byte array",
                new byte[0], StringUtilities.decode(""));

        // Odd length string – the implementation pads a leading zero before decoding
        // "ABC" becomes "0ABC" → bytes {0x0A, 0xBC}
        String oddHex = "ABC";
        byte[] expectedOdd = new byte[] {0x0A, (byte) 0xBC};
        assertArrayEquals("Odd‑length hex should be padded with a leading zero and decoded",
                expectedOdd, StringUtilities.decode(oddHex));

        // Non‑hex characters – should throw IllegalArgumentException
        try {
            StringUtilities.decode("ZZ");
            fail("Expected IllegalArgumentException for non‑hex characters");
        } catch (IllegalArgumentException ignored) {
            // Expected path
        }
    }
}
