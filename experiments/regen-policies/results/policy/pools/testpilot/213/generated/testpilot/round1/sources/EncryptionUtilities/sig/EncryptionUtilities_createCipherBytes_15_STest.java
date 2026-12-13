package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class EncryptionUtilities_createCipherBytes_15_STest {

    @Test
    public void testCreateCipherBytes() {
        String key = "testKey";

        // bitsNeeded = 128 (16 bytes)
        int bits128 = 128;
        byte[] bytes128First = EncryptionUtilities.createCipherBytes(key, bits128);
        byte[] bytes128Second = EncryptionUtilities.createCipherBytes(key, bits128);

        // Verify non‑null and correct length
        assertNotNull("Result should not be null for 128 bits", bytes128First);
        assertEquals("Length should be bitsNeeded/8 for 128 bits", bits128 / 8, bytes128First.length);

        // Verify deterministic output for same inputs
        assertArrayEquals("Repeated calls with same key and bitsNeeded must return identical arrays",
                bytes128First, bytes128Second);

        // bitsNeeded = 256 (32 bytes) – different length
        int bits256 = 256;
        byte[] bytes256 = EncryptionUtilities.createCipherBytes(key, bits256);
        assertNotNull("Result should not be null for 256 bits", bytes256);
        assertEquals("Length should be bitsNeeded/8 for 256 bits", bits256 / 8, bytes256.length);

        // Ensure that different bitsNeeded produce different sized arrays
        assertNotEquals("Arrays for different bitsNeeded should have different lengths",
                bytes128First.length, bytes256.length);

        // bitsNeeded = 0 – should return an empty array (not null)
        int bits0 = 0;
        byte[] bytes0 = EncryptionUtilities.createCipherBytes(key, bits0);
        assertNotNull("Result should not be null for 0 bits", bytes0);
        assertEquals("Length should be 0 for bitsNeeded = 0", 0, bytes0.length);
    }
}
