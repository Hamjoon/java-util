package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_encode_17_SBTest {

    @Test
    public void testEncode() {
        // Typical byte array – verify hex conversion (upper‑case, as produced by StringUtilities.encode)
        byte[] data = new byte[] {0x00, 0x0F, (byte) 0xA5, (byte) 0xFF};
        String expected = "000FA5FF";
        assertEquals("Hex encoding of mixed bytes failed", expected, StringUtilities.encode(data));

        // Empty array should yield an empty string
        assertEquals("Encoding of empty array should be empty string", "", StringUtilities.encode(new byte[0]));

        // Null argument should result in a NullPointerException
        try {
            StringUtilities.encode(null);
            fail("Expected NullPointerException when encoding null byte array");
        } catch (NullPointerException ignored) {
            // Expected outcome
        }
    }
}
