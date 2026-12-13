package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;

public class EncryptionUtilities_createCipherBytes_15_STest {

    @Test
    public void testCreateCipherBytes() {
        // -----------------------------------------------------------------
        // 1. Normal operation – 128 bits (16 bytes) with a given key
        // -----------------------------------------------------------------
        byte[] bytes128a = EncryptionUtilities.createCipherBytes("mySecretKey", 128);
        assertNotNull("Result should not be null", bytes128a);
        assertEquals("Length should match bitsNeeded/8", 128 / 8, bytes128a.length);

        // -----------------------------------------------------------------
        // 2. Determinism – same key / same bits yields identical byte array
        // -----------------------------------------------------------------
        byte[] bytes128b = EncryptionUtilities.createCipherBytes("mySecretKey", 128);
        assertArrayEquals("Repeated call with same parameters must return identical bytes",
                bytes128a, bytes128b);

        // -----------------------------------------------------------------
        // 3. Different key produces a different cipher byte array
        // -----------------------------------------------------------------
        byte[] bytes128c = EncryptionUtilities.createCipherBytes("differentKey", 128);
        assertNotNull("Result for a different key should not be null", bytes128c);
        assertEquals("Length should still match bitsNeeded/8", 128 / 8, bytes128c.length);
        assertFalse("Different keys should not produce the same byte array",
                Arrays.equals(bytes128a, bytes128c));

        // -----------------------------------------------------------------
        // 4. Invalid bitsNeeded (not a multiple of 8) should throw IllegalArgumentException
        // -----------------------------------------------------------------
        try {
            EncryptionUtilities.createCipherBytes("mySecretKey", 130);
            fail("Expected IllegalArgumentException for bitsNeeded not divisible by 8");
        } catch (IllegalArgumentException expected) {
            // Expected path – test passes
        }
    }
}
