package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;

public class EncryptionUtilities_getSHA512Digest_14_SBTest {

    @Test
    public void testGetSHA512Digest() throws Exception {
        // Obtain two separate MessageDigest instances
        MessageDigest md1 = EncryptionUtilities.getSHA512Digest();
        MessageDigest md2 = EncryptionUtilities.getSHA512Digest();

        // They should not be the same object
        assertNotSame("Two calls should return distinct MessageDigest instances", md1, md2);

        // Verify the algorithm name is exactly SHA-512
        assertEquals("Algorithm name should be SHA-512", "SHA-512", md1.getAlgorithm());
        assertEquals("Algorithm name should be SHA-512", "SHA-512", md2.getAlgorithm());

        // Prepare test data
        byte[] data = "OpenAI".getBytes(StandardCharsets.UTF_8);

        // Compute digests
        byte[] hash1 = md1.digest(data);
        byte[] hash2 = md2.digest(data);

        // The digests must be equal for the same input
        assertArrayEquals("Digests of identical input must match", hash1, hash2);

        // SHA‑512 produces a 512‑bit (64‑byte) hash
        assertEquals("SHA-512 hash length must be 64 bytes", 64, hash1.length);

        // Verify that the digest can be reused after reset
        md1.reset();
        byte[] hash1Again = md1.digest(data);
        assertArrayEquals("Digest after reset must be identical", hash1, hash1Again);
    }
}
