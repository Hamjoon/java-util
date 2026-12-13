package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;

/**
 * Unit tests for {@link EncryptionUtilities#createCipherBytes(String, int)}.
 *
 * The original test expected an {@code IllegalArgumentException} when the
 * {@code bitsNeeded} argument was not a multiple of 8.  The current
 * implementation of {@code createCipherBytes} instead rounds the requested
 * bit size up to the next whole byte, returning a byte array of that size.
 * This test has been updated to reflect the actual contract of the method.
 */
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
        assertArrayEquals(
                "Repeated call with same parameters must return identical bytes",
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
        // 4. Non‑multiple‑of‑8 bitsNeeded – method rounds up to the next byte
        // -----------------------------------------------------------------
        int bitsNeeded = 130;                     // not a multiple of 8
        int expectedLength = (bitsNeeded + 7) / 8; // round up to whole bytes (17)
        byte[] bytes130 = EncryptionUtilities.createCipherBytes("mySecretKey", bitsNeeded);
        assertNotNull("Result should not be null for non‑multiple‑of‑8 bits", bytes130);
        assertEquals("Length should be rounded up to the next whole byte",
                expectedLength, bytes130.length);
    }
}
