package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_decode_16_SBUTest {

    @Test
    public void testDecode() {
        // 1. Normal hex string (uppercase)
        String hexUpper = "1F8B3C";
        byte[] expectedUpper = new byte[]{(byte) 0x1F, (byte) 0x8B, (byte) 0x3C};
        assertArrayEquals("Upper‑case hex should decode correctly", expectedUpper,
                StringUtilities.decode(hexUpper));

        // 2. Normal hex string (mixed case) – Character.digit handles both cases
        String hexMixed = "a0B1";
        byte[] expectedMixed = new byte[]{(byte) 0xA0, (byte) 0xB1};
        assertArrayEquals("Mixed‑case hex should decode correctly", expectedMixed,
                StringUtilities.decode(hexMixed));

        // 3. Empty string – should return an empty byte array, not null
        String empty = "";
        byte[] expectedEmpty = new byte[0];
        assertArrayEquals("Empty string should decode to empty array", expectedEmpty,
                StringUtilities.decode(empty));

        // 4. Odd‑length string – should return null per implementation contract
        String oddLength = "1F8";
        assertNull("Odd‑length hex string must return null", StringUtilities.decode(oddLength));
    }
}
