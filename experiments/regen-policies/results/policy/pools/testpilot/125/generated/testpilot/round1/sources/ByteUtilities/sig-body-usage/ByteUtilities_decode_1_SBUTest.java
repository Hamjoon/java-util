package com.cedarsoftware.util;

import com.cedarsoftware.util.ByteUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ByteUtilities_decode_1_SBUTest {

    @Test
    public void testDecode() {
        // ----- Valid hex string (upper‑case) -----
        byte[] expected = new byte[] {(byte)0x1F, (byte)0x8B, (byte)0x3C};
        byte[] actual = ByteUtilities.decode("1F8B3C");
        assertArrayEquals("Decoding a valid upper‑case hex string failed", expected, actual);

        // ----- Valid hex string (lower‑case) -----
        byte[] actualLower = ByteUtilities.decode("1f8b3c");
        assertArrayEquals("Decoding a valid lower‑case hex string failed", expected, actualLower);

        // ----- Invalid hex string (odd length) -----
        assertNull("Decoding an odd‑length hex string should return null", ByteUtilities.decode("1F8"));

        // ----- Non‑hex characters (should produce -1 digits) -----
        // Character.digit returns -1 for non‑hex chars, so hi = lo = -1 → hi*16+lo = -17 → (byte)0xEF
        byte[] nonHex = ByteUtilities.decode("ZZ");
        assertNotNull("Decoding non‑hex characters should not return null", nonHex);
        assertEquals("Result length for non‑hex input should be 1", 1, nonHex.length);
        assertEquals("Decoded byte for \"ZZ\" should be 0xEF", (byte)0xEF, nonHex[0]);
    }
}
