package com.cedarsoftware.util;

import com.cedarsoftware.util.ByteUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ByteUtilities_decode_2_SBDTest {

    @Test
    public void testDecode() {
        // ----- Valid hexadecimal string (mixed case) -----
        String validHex = "0A1b2C";
        byte[] expected = new byte[] { (byte)0x0A, (byte)0x1B, (byte)0x2C };
        byte[] actual = ByteUtilities.decode(validHex);
        assertNotNull("Decoding a valid even‑length hex string should not return null", actual);
        assertArrayEquals("Decoded bytes do not match expected values", expected, actual);

        // ----- Odd length string should return null -----
        String oddLength = "ABC";
        assertNull("Decoding an odd‑length string must return null", ByteUtilities.decode(oddLength));

        // ----- String containing non‑hex characters should return null -----
        String invalidChars = "GG";
        assertNull("Decoding a string with non‑hex characters must return null", ByteUtilities.decode(invalidChars));

        // ----- Empty string should return an empty byte array -----
        String empty = "";
        byte[] emptyResult = ByteUtilities.decode(empty);
        assertNotNull("Decoding an empty string should not return null", emptyResult);
        assertEquals("Empty string should produce an empty byte array", 0, emptyResult.length);
    }
}
