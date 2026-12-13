package com.cedarsoftware.util;

import com.cedarsoftware.util.ByteUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ByteUtilities_toHexChar_1_STest {

    @Test
    public void testToHexChar() {
        // Expected hexadecimal characters for values 0‑15 (upper‑case, as ByteUtilities.toHexChar returns upper‑case)
        char[] expected = {
                '0', '1', '2', '3', '4', '5', '6', '7',
                '8', '9', 'A', 'B', 'C', 'D', 'E', 'F'
        };

        // Verify each value maps to the correct character
        for (int i = 0; i < expected.length; i++) {
            char actual = ByteUtilities.toHexChar(i);
            assertEquals("Incorrect hex character for value " + i, expected[i], actual);
        }

        // Spot‑check a couple of boundary values to ensure consistency
        assertEquals('0', ByteUtilities.toHexChar(0));
        assertEquals('F', ByteUtilities.toHexChar(15));
    }
}
