package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.security.MessageDigest;
import java.util.Arrays;

public class EncryptionUtilities_getSHA512Digest_14_SDTest {

    @Test
    public void testGetSHA512Digest() {
        // Obtain two separate MessageDigest instances
        MessageDigest md1 = EncryptionUtilities.getSHA512Digest();
        MessageDigest md2 = EncryptionUtilities.getSHA512Digest();

        // Basic sanity checks
        assertNotNull("Digest instance should not be null", md1);
        assertNotNull("Digest instance should not be null", md2);
        assertEquals("Algorithm should be SHA-512", "SHA-512", md1.getAlgorithm());
        assertEquals("Algorithm should be SHA-512", "SHA-512", md2.getAlgorithm());

        // Verify that each call returns a distinct instance
        assertNotSame("Each call should return a new MessageDigest instance", md1, md2);

        // Verify digest length (SHA‑512 produces a 512‑bit / 64‑byte hash)
        assertEquals("SHA-512 digest length should be 64 bytes", 64, md1.getDigestLength());

        // Compute a digest for a known input and verify size and consistency
        byte[] input = "test".getBytes();
        byte[] digest1 = md1.digest(input);
        byte[] digest2 = md2.digest(input);

        assertEquals("Digest length should be 64 bytes", 64, digest1.length);
        assertEquals("Digest length should be 64 bytes", 64, digest2.length);
        assertTrue("Two independent digests of the same input must be equal",
                Arrays.equals(digest1, digest2));
    }
}
