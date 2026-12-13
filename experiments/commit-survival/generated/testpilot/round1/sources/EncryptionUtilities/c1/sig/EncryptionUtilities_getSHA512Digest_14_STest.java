package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

public class EncryptionUtilities_getSHA512Digest_14_STest {

    @Test
    public void testGetSHA512Digest() throws NoSuchAlgorithmException {
        // Obtain the SHA‑512 MessageDigest from the utility class
        MessageDigest digest = EncryptionUtilities.getSHA512Digest();

        // Basic sanity checks
        assertNotNull("Digest should not be null", digest);
        assertEquals("Digest algorithm should be SHA-512", "SHA-512", digest.getAlgorithm());

        // Prepare test data
        byte[] data = "The quick brown fox jumps over the lazy dog".getBytes(StandardCharsets.UTF_8);

        // Compute the digest using the returned instance
        byte[] result = digest.digest(data);
        assertNotNull("Resulting hash should not be null", result);
        assertEquals("SHA‑512 hash length must be 64 bytes", 64, result.length);

        // Compute the expected hash using a fresh MessageDigest instance
        MessageDigest expectedDigest = MessageDigest.getInstance("SHA-512");
        byte[] expected = expectedDigest.digest(data);

        // Verify that both digests are identical
        assertTrue("Digest produced by EncryptionUtilities must match standard SHA‑512 output",
                Arrays.equals(expected, result));
    }
}
