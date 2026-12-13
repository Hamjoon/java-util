package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class EncryptionUtilities_getDigest_7_STest {

    @Test
    public void testGetDigest() throws NoSuchAlgorithmException {
        // Verify that a known algorithm returns a non‑null MessageDigest with the correct algorithm name
        MessageDigest md1 = EncryptionUtilities.getDigest("SHA-256");
        assertNotNull("Digest should not be null for SHA-256", md1);
        assertEquals("Algorithm name should be SHA-256", "SHA-256", md1.getAlgorithm());

        // Verify that a second call returns a distinct instance (MessageDigest objects are not guaranteed to be the same)
        MessageDigest md2 = EncryptionUtilities.getDigest("SHA-256");
        assertNotNull("Second digest should not be null for SHA-256", md2);
        assertEquals("Algorithm name should be SHA-256 on second call", "SHA-256", md2.getAlgorithm());
        assertNotSame("Two calls should produce distinct MessageDigest instances", md1, md2);

        // Verify that an alternative, valid algorithm works as expected
        MessageDigest md3 = EncryptionUtilities.getDigest("MD5");
        assertNotNull("Digest should not be null for MD5", md3);
        assertEquals("Algorithm name should be MD5", "MD5", md3.getAlgorithm());

        // Verify that an unknown algorithm results in a NoSuchAlgorithmException wrapped in a RuntimeException
        try {
            EncryptionUtilities.getDigest("NON_EXISTENT_ALGO");
            fail("Expected a RuntimeException due to unknown algorithm");
        } catch (RuntimeException e) {
            // The underlying cause should be NoSuchAlgorithmException
            assertTrue("Cause should be NoSuchAlgorithmException",
                    e.getCause() instanceof NoSuchAlgorithmException);
        }
    }
}
