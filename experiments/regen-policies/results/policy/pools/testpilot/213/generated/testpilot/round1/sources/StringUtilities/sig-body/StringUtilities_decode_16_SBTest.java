package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_decode_16_SBTest {

    @Test
    public void testDecode() {
        // Valid even‑length hex string
        String hex = "0A1B2C";
        byte[] expected = new byte[] { (byte) 0x0A, (byte) 0x1B, (byte) 0x2C };
        assertArrayEquals("Decoding a normal hex string failed", expected, StringUtilities.decode(hex));

        // Empty string should yield an empty byte array
        assertArrayEquals("Decoding an empty string should return an empty array",
                new byte[0], StringUtilities.decode(""));

        // Odd‑length string should return null
        assertNull("Decoding an odd‑length string should return null", StringUtilities.decode("ABC"));
    }
}
