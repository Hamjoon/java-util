package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_decode_16_SBTest {

    @Test
    public void testDecode() {
        // 1. Normal even‑length hex string (mixed case)
        String hex = "0A1b2C3d";
        byte[] expected = new byte[] { 0x0A, 0x1B, 0x2C, 0x3D };
        assertArrayEquals("Decoding a standard hex string failed", expected, StringUtilities.decode(hex));

        // 2. Odd length input should return null
        assertNull("Odd‑length string should produce null", StringUtilities.decode("ABC"));

        // 3. Empty string should return an empty byte array
        assertArrayEquals("Empty string should produce empty array", new byte[0], StringUtilities.decode(""));

        // 4. All lower‑case hex characters
        String lower = "deadbeef";
        byte[] expectedLower = new byte[] { (byte)0xDE, (byte)0xAD, (byte)0xBE, (byte)0xEF };
        assertArrayEquals("Lower‑case hex decoding failed", expectedLower, StringUtilities.decode(lower));

        // 5. Mixed case with leading zeroes
        String mixed = "aF00FF";
        byte[] expectedMixed = new byte[] { (byte)0xAF, 0x00, (byte)0xFF };
        assertArrayEquals("Mixed‑case hex decoding failed", expectedMixed, StringUtilities.decode(mixed));
    }
}
