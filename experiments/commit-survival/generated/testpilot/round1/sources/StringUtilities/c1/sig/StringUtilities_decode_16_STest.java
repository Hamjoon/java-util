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

        // Hex string with a leading '0x' prefix – many implementations treat it as valid
        String prefixedHex = "0xFFEE";
        byte[] expectedPrefixed = new byte[] { (byte)0xFF, (byte)0xEE };
        byte[] actualPrefixed = StringUtilities.decode(prefixedHex);
        assertArrayEquals("Hex string with 0x prefix was not decoded correctly", expectedPrefixed, actualPrefixed);
    }
}
