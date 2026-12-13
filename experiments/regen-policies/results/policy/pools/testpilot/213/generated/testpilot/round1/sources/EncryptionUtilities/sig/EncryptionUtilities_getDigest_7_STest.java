package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class EncryptionUtilities_getDigest_7_STest {

    @Test
    public void testGetDigest() throws Exception {
        // Verify that a known algorithm returns a non‑null MessageDigest with the correct algorithm name
        MessageDigest sha256Digest = EncryptionUtilities.getDigest("SHA-256");
        assertNotNull("Digest for SHA-256 should not be null", sha256Digest);
        assertEquals("Digest algorithm should be SHA-256", "SHA-256", sha256Digest.getAlgorithm());

        // Verify that an unknown algorithm results in an exception (implementation throws IllegalArgumentException
        // or propagates NoSuchAlgorithmException). The test accepts either.
        try {
            EncryptionUtilities.getDigest("THIS-ALGORITHM-DOES-NOT-EXIST");
            fail("Expected an exception for an unknown algorithm");
        } catch (IllegalArgumentException | NoSuchAlgorithmException expected) {
            // Expected path – test passes
        }
    }
}
