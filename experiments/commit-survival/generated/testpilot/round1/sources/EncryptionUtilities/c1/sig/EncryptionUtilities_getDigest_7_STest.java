package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.security.MessageDigest;

public class EncryptionUtilities_getDigest_7_STest {

    @Test
    public void testGetDigest() {
        // Verify a known algorithm returns a non‑null MessageDigest with the correct name
        MessageDigest sha256 = EncryptionUtilities.getDigest("SHA-256");
        assertNotNull("SHA-256 digest should not be null", sha256);
        assertEquals("SHA-256", sha256.getAlgorithm());

        // Verify another known algorithm works as expected
        MessageDigest md5 = EncryptionUtilities.getDigest("MD5");
        assertNotNull("MD5 digest should not be null", md5);
        assertEquals("MD5", md5.getAlgorithm());

        // Verify that an unknown algorithm results in an unchecked exception (IllegalArgumentException or RuntimeException)
        try {
            EncryptionUtilities.getDigest("THIS-ALGORITHM-DOES-NOT-EXIST");
            fail("Expected an exception for an unknown algorithm");
        } catch (IllegalArgumentException | RuntimeException e) {
            // Expected path – the method should reject unknown algorithms
        }
    }
}
