package com.cedarsoftware.util;

import com.cedarsoftware.util.ByteUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ByteUtilities_toHexChar_1_SBTest {

    @Test
    public void testToHexChar() {
        // Test all possible low‑order nibble values (0‑15)
        for (int i = 0; i <= 15; i++) {
            char expected;
            if (i < 10) {
                expected = (char) ('0' + i);
            } else {
                // ByteUtilities.toHexChar returns upper‑case letters for values 10‑15
                expected = (char) ('A' + (i - 10));
            }
            assertEquals("Failed for value " + i, expected, ByteUtilities.toHexChar(i));
        }

        // Test values outside the 0‑15 range to verify masking with 0x0f
        int[] outOfRange = { 0x10, 0x1F, 0x20, 0x2A, -1, -16, 255, 256, 1023 };
        for (int v : outOfRange) {
            int masked = v & 0x0f;
            char expected;
            if (masked < 10) {
                expected = (char) ('0' + masked);
            } else {
                // Upper‑case for masked values 10‑15
                expected = (char) ('A' + (masked - 10));
            }
            assertEquals("Failed for out‑of‑range value " + v, expected, ByteUtilities.toHexChar(v));
        }
    }
}
