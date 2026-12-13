package com.cedarsoftware.util;

import com.cedarsoftware.util.ByteUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ByteUtilities_decode_1_SBTest {

    @Test
    public void testDecode() {
        // 1. Valid even‑length hex string
        String hex = "0A1BFF00";
        byte[] expected = new byte[] { (byte)0x0A, (byte)0x1B, (byte)0xFF, (byte)0x00 };
        byte[] actual = ByteUtilities.decode(hex);
        assertArrayEquals("Decoded bytes should match expected values", expected, actual);

        // 2. Odd‑length string should yield null
        String odd = "ABC";
        assertNull("Decoding an odd‑length string should return null", ByteUtilities.decode(odd));

        // 3. Empty string should return an empty (non‑null) array
        String empty = "";
        byte[] emptyResult = ByteUtilities.decode(empty);
        assertNotNull("Empty string should not return null", emptyResult);
        assertEquals("Empty string should return array of length 0", 0, emptyResult.length);
    }
}
