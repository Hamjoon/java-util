package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_decode_16_SUTest {

    @Test
    public void testDecode() {
        // Valid hex string – mixed case, even length
        String hex = "1F8b3C";
        byte[] expected = new byte[] { (byte)0x1F, (byte)0x8B, (byte)0x3C };
        assertArrayEquals("Decoding a valid hex string should return the correct byte array",
                expected, StringUtilities.decode(hex));

        // Valid hex string – lower‑case, even length
        String lowerHex = "deadbeef";
        byte[] lowerExpected = new byte[] { (byte)0xDE, (byte)0xAD, (byte)0xBE, (byte)0xEF };
        assertArrayEquals("Decoding a lower‑case hex string should be case‑insensitive",
                lowerExpected, StringUtilities.decode(lowerHex));

        // Invalid hex string – odd length
        String oddLength = "1F8";
        assertNull("Decoding an odd‑length hex string should return null",
                StringUtilities.decode(oddLength));

        // Invalid hex string – contains non‑hex characters
        // The current implementation treats non‑hex characters as zeroes.
        String badChars = "ZZ11";
        byte[] badCharsExpected = new byte[] { (byte)0x00, (byte)0x11 };
        assertArrayEquals("Decoding a string with non‑hex characters should treat them as zeroes",
                badCharsExpected, StringUtilities.decode(badChars));

        // Empty string – should return an empty byte array (not null)
        String empty = "";
        byte[] emptyExpected = new byte[0];
        assertArrayEquals("Decoding an empty string should return an empty byte array",
                emptyExpected, StringUtilities.decode(empty));
    }
}
