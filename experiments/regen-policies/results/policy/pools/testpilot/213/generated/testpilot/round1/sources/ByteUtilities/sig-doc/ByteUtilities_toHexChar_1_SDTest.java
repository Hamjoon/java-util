package com.cedarsoftware.util;

import com.cedarsoftware.util.ByteUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ByteUtilities_toHexChar_1_SDTest {

    @Test
    public void testToHexChar() {
        // Expected mapping for values 0 through 15
        char[] expected = {
                '0', '1', '2', '3', '4', '5', '6', '7',
                '8', '9', 'A', 'B', 'C', 'D', 'E', 'F'
        };

        for (int i = 0; i < expected.length; i++) {
            char result = ByteUtilities.toHexChar(i);
            assertEquals("Incorrect hex char for value " + i, expected[i], result);
        }
    }
}
