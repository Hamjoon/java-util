package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_decode_16_SBTest {

    @Test
    public void testDecode() {
        // Normal even‑length hex string, mixed case
        byte[] result = StringUtilities.decode("0a1B2c");
        assertNotNull("Result should not be null for even length input", result);
        assertArrayEquals("Hex string should be decoded correctly",
                new byte[] { 0x0A, 0x1B, 0x2C }, result);

        // Empty string should yield an empty byte array
        byte[] emptyResult = StringUtilities.decode("");
        assertNotNull("Empty string should return a non‑null empty array", emptyResult);
        assertEquals("Empty string should produce array of length 0", 0, emptyResult.length);

        // Odd‑length string should return null
        assertNull("Odd‑length input must return null", StringUtilities.decode("ABC"));
    }
}
