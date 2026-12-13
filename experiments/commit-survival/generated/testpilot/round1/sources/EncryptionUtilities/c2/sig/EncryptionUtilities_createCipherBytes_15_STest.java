package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link EncryptionUtilities#createCipherBytes(String, int)}.
 * The method is expected to return a deterministic byte array whose length
 * matches the number of bits requested (rounded up to whole bytes).
 */
public class EncryptionUtilities_createCipherBytes_15_STest {

    @Test
    public void testCreateCipherBytes() {
        // Same key & same bit length must produce identical output
        byte[] first = EncryptionUtilities.createCipherBytes("mySecretKey", 128);
        byte[] second = EncryptionUtilities.createCipherBytes("mySecretKey", 128);
        assertNotNull("Result must not be null", first);
        assertNotNull("Result must not be null", second);
        assertEquals("Byte array length must match 128 bits (16 bytes)", 16, first.length);
        assertArrayEquals("Repeated calls with same parameters must be deterministic", first, second);

        // Different key should produce a different byte array (high probability)
        byte[] differentKey = EncryptionUtilities.createCipherBytes("anotherKey", 128);
        assertNotNull(differentKey);
        assertEquals(16, differentKey.length);
        assertThat("Different keys should not yield the same cipher bytes",
                differentKey, Matchers.not(Matchers.equalTo(first)));

        // Different bit length must change the size of the returned array
        byte[] smaller = EncryptionUtilities.createCipherBytes("mySecretKey", 64);
        assertNotNull(smaller);
        assertEquals("64 bits should result in 8 bytes", 8, smaller.length);
        // The smaller array should be a prefix of the larger one if the implementation
        // simply truncates; we do not assert this because it is implementation‑specific,
        // but we ensure they are not identical objects.
        assertThat("Arrays of different sizes must not be equal", smaller, Matchers.not(Matchers.equalTo(first)));
    }
}
