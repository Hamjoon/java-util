package com.cedarsoftware.util;

import com.cedarsoftware.util.ByteUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ByteUtilities_decode_1_SDUTest {

    @Test
    public void testDecode() {
        // 1. Valid mixed‑case hex string
        byte[] expected = new byte[] { (byte)0x1F, (byte)0x8B, (byte)0x3C };
        byte[] actual = ByteUtilities.decode("1F8B3C");
        assertNotNull("decode should not return null for a valid even‑length hex string", actual);
        assertArrayEquals("decode should correctly convert hex to bytes", expected, actual);

        // 2. Empty string yields an empty array (not null)
        byte[] empty = ByteUtilities.decode("");
        assertNotNull("decode should return a non‑null array for empty string", empty);
        assertEquals("empty string should produce zero‑length array", 0, empty.length);

        // 3. Odd length string returns null
        assertNull("decode should return null for odd‑length input", ByteUtilities.decode("1F8"));

        // 4. Non‑hex characters cause null result
        assertNull("decode should return null for input containing non‑hex characters", ByteUtilities.decode("ZZ"));

        // 5. Case‑insensitive handling
        byte[] mixedCaseExpected = new byte[] { (byte)0xAB, (byte)0xCD };
        byte[] mixedCaseActual = ByteUtilities.decode("aBcD");
        assertNotNull("decode should handle lower‑case hex digits", mixedCaseActual);
        assertArrayEquals("decode should be case‑insensitive", mixedCaseExpected, mixedCaseActual);
    }
}
