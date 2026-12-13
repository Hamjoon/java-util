package com.cedarsoftware.util;

import com.cedarsoftware.util.ByteUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ByteUtilities_decode_1_SUTest {

    @Test
    public void testDecode() {
        // ----- valid uppercase hex string -----
        String hexUpper = "1F8B3C";
        byte[] expected = new byte[] { (byte)0x1F, (byte)0x8B, (byte)0x3C };
        byte[] actualUpper = ByteUtilities.decode(hexUpper);
        assertArrayEquals("Decoding uppercase hex should match expected bytes", expected, actualUpper);

        // ----- valid lowercase hex string (should be case‑insensitive) -----
        String hexLower = "1f8b3c";
        byte[] actualLower = ByteUtilities.decode(hexLower);
        assertArrayEquals("Decoding lowercase hex should match expected bytes", expected, actualLower);

        // ----- odd length string (invalid) -----
        String oddLength = "1F8";
        assertNull("Decoding an odd‑length hex string should return null", ByteUtilities.decode(oddLength));

        // ----- non‑hex characters (invalid) -----
        String nonHex = "1G8B3C";
        assertNull("Decoding a string with non‑hex characters should return null", ByteUtilities.decode(nonHex));

        // ----- empty string (valid, should return empty array) -----
        String empty = "";
        byte[] emptyResult = ByteUtilities.decode(empty);
        assertNotNull("Decoding an empty string should not return null", emptyResult);
        assertEquals("Decoding an empty string should return an array of length 0", 0, emptyResult.length);
    }
}
