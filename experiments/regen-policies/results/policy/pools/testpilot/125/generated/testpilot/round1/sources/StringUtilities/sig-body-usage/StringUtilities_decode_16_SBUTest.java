package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_decode_16_SBUTest {

    @Test
    public void testDecode() {
        // ----- valid hex string (uppercase) -----
        byte[] expectedUpper = new byte[] { (byte) 0x1F, (byte) 0x8B, (byte) 0x3C };
        assertArrayEquals("Upper‑case hex should decode correctly", expectedUpper,
                StringUtilities.decode("1F8B3C"));

        // ----- valid hex string (lowercase) -----
        byte[] expectedLower = new byte[] { (byte) 0xA0, (byte) 0xB1 };
        assertArrayEquals("Lower‑case hex should decode correctly", expectedLower,
                StringUtilities.decode("a0b1"));

        // ----- odd length string -> null -----
        assertNull("Odd‑length hex string must return null", StringUtilities.decode("1F8"));

        // ----- non‑hex characters are interpreted as -1 by Character.digit -----
        // "ZZ" -> hi = lo = -1 => (-1 * 16 + -1) = -17 => (byte)0xEF
        byte[] nonHexResult = StringUtilities.decode("ZZ");
        assertNotNull("Non‑hex characters should still produce a byte array", nonHexResult);
        assertEquals("Result length for \"ZZ\" should be 1", 1, nonHexResult.length);
        assertEquals("Byte value for \"ZZ\" should be (byte)0xEF", (byte) 0xEF, nonHexResult[0]);
    }
}
