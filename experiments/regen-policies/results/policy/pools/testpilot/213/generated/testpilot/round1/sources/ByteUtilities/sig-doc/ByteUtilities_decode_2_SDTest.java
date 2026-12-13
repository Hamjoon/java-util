package com.cedarsoftware.util;

import com.cedarsoftware.util.ByteUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ByteUtilities_decode_2_SDTest {

    @Test
    public void testDecode() {
        // Valid uppercase hex string
        byte[] result1 = ByteUtilities.decode("0A1B2C");
        byte[] expected1 = new byte[] { (byte)0x0A, (byte)0x1B, (byte)0x2C };
        assertArrayEquals("Decoding uppercase hex failed", expected1, result1);

        // Valid lowercase hex string
        byte[] result2 = ByteUtilities.decode("ff00aa");
        byte[] expected2 = new byte[] { (byte)0xFF, (byte)0x00, (byte)0xAA };
        assertArrayEquals("Decoding lowercase hex failed", expected2, result2);

        // Empty string should yield an empty array (not null)
        byte[] result3 = ByteUtilities.decode("");
        assertNotNull("Empty string should not return null", result3);
        assertEquals("Empty string should return zero‑length array", 0, result3.length);

        // Odd length string should return null
        assertNull("Odd length input should return null", ByteUtilities.decode("ABC"));

        // Non‑hex characters should return null
        assertNull("Non‑hex characters should return null", ByteUtilities.decode("GG"));
    }
}
