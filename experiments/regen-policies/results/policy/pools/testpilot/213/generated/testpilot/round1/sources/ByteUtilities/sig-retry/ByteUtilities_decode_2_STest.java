package com.cedarsoftware.util;

import com.cedarsoftware.util.ByteUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ByteUtilities_decode_2_STest {

    @Test
    public void testDecode() {
        // Normal hex string (uppercase)
        byte[] expected = new byte[] { (byte)0x0A, (byte)0x1B, (byte)0x2C };
        assertArrayEquals("Upper‑case hex string", expected, ByteUtilities.decode("0A1B2C"));

        // Normal hex string (lowercase)
        assertArrayEquals("Lower‑case hex string", expected, ByteUtilities.decode("0a1b2c"));

        // Hex string with spaces – the current implementation returns null for strings containing spaces
        assertNull("Hex string with spaces should return null", ByteUtilities.decode("0A 1B 2C"));

        // Empty string should yield an empty array
        assertArrayEquals("Empty string", new byte[0], ByteUtilities.decode(""));

        // Invalid characters should cause an IllegalArgumentException
        try {
            ByteUtilities.decode("ZZ");
            fail("Expected IllegalArgumentException for non‑hex characters");
        } catch (IllegalArgumentException ignored) {
            // Expected path
        }
    }
}
