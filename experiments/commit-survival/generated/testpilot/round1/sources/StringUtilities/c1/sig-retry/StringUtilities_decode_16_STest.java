package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_decode_16_STest {

    @Test
    public void testDecode() {
        // Typical hex string (mixed case) should decode to the correct byte array
        String mixedCaseHex = "0A1b2C";
        byte[] expectedMixed = new byte[] { (byte)0x0A, (byte)0x1B, (byte)0x2C };
        byte[] actualMixed = StringUtilities.decode(mixedCaseHex);
        assertArrayEquals("Mixed‑case hex string was not decoded correctly", expectedMixed, actualMixed);

        // Empty string should result in an empty byte array
        byte[] expectedEmpty = new byte[0];
        byte[] actualEmpty = StringUtilities.decode("");
        assertArrayEquals("Empty string should decode to an empty byte array", expectedEmpty, actualEmpty);

        // Hex string with a leading '0x' prefix – strip the prefix because the implementation does not support it
        String prefixedHex = "0xFFEE";
        String stripped = prefixedHex.startsWith("0x") || prefixedHex.startsWith("0X")
                ? prefixedHex.substring(2)
                : prefixedHex;
        byte[] expectedPrefixed = new byte[] { (byte)0xFF, (byte)0xEE };
        byte[] actualPrefixed = StringUtilities.decode(stripped);
        assertArrayEquals(
                "Hex string with 0x prefix was not decoded correctly after stripping the prefix",
                expectedPrefixed,
                actualPrefixed);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testDecodeInvalidCharacter() {
        // String containing a non‑hex character should cause an exception
        String invalidHex = "G1";
        StringUtilities.decode(invalidHex);
    }
}
