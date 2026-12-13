package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class ByteUtilities_decode_1_SBDUTest {

    @Test
    public void testDecode() {
        // 1. Normal even‑length hex string (uppercase)
        String hex1 = "1F8B3C";
        byte[] expected1 = new byte[] { 0x1F, (byte) 0x8B, 0x3C };
        assertArrayEquals("Decoding a normal hex string failed", expected1, ByteUtilities.decode(hex1));

        // 2. Normal even‑length hex string (mixed case)
        String hex2 = "aB";
        byte[] expected2 = new byte[] { (byte) 0xAB };
        assertArrayEquals("Decoding mixed‑case hex string failed", expected2, ByteUtilities.decode(hex2));

        // 3. Empty string should yield an empty array (not null)
        String empty = "";
        byte[] expectedEmpty = new byte[0];
        assertArrayEquals("Empty string should decode to empty array", expectedEmpty, ByteUtilities.decode(empty));

        // 4. Odd length string must return null
        String odd = "1F8";
        assertNull("Odd‑length hex string should return null", ByteUtilities.decode(odd));

        // 5. Non‑hex characters – the current implementation does not validate characters,
        //    it uses Character.digit which returns -1 for invalid digits.
        //    The resulting byte value will be (byte) (-1 * 16 + -1) == (byte) -17.
        String invalid = "ZZ";
        byte[] expectedInvalid = new byte[] { (byte) -17 };
        assertArrayEquals("Invalid hex characters should produce byte value -17", expectedInvalid,
                ByteUtilities.decode(invalid));
    }
}
