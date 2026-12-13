package com.cedarsoftware.util;

import com.cedarsoftware.util.ByteUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ByteUtilities_toHexChar_1_SBDTest {

    @Test
    public void testToHexChar() {
        // Expected mapping for values 0 through 15
        char[] expected = {
                '0', '1', '2', '3', '4', '5', '6', '7',
                '8', '9', 'A', 'B', 'C', 'D', 'E', 'F'
        };

        // Verify exact mapping for the full range 0‑15
        for (int i = 0; i < 16; i++) {
            assertEquals("Incorrect hex char for value " + i,
                    expected[i], ByteUtilities.toHexChar(i));
        }

        // Verify that values outside 0‑15 are masked to the low 4 bits
        // 16 -> 0, 31 -> F, -1 -> F, -16 -> 0, 255 -> F, 256 -> 0
        int[] outOfRange = {16, 31, -1, -16, 255, 256, 1023, -1025};
        char[] expectedMasked = {
                '0', // 16 & 0x0F = 0
                'F', // 31 & 0x0F = 15
                'F', // -1 & 0x0F = 15
                '0', // -16 & 0x0F = 0
                'F', // 255 & 0x0F = 15
                '0', // 256 & 0x0F = 0
                'F', // 1023 & 0x0F = 15
                'F'  // -1025 & 0x0F = 15
        };

        for (int i = 0; i < outOfRange.length; i++) {
            assertEquals("Incorrect hex char for out‑of‑range value " + outOfRange[i],
                    expectedMasked[i], ByteUtilities.toHexChar(outOfRange[i]));
        }
    }
}
