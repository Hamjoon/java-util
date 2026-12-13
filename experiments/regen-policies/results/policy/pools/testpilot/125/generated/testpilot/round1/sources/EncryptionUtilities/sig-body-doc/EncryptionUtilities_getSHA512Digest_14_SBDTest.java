package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;

import java.security.MessageDigest;

import static org.junit.Assert.*;

public class EncryptionUtilities_getSHA512Digest_14_SBDTest {

    @Test
    public void testGetSHA512Digest() {
        // Obtain the first digest instance
        MessageDigest digest1 = EncryptionUtilities.getSHA512Digest();
        assertNotNull("Digest instance should not be null", digest1);
        assertEquals("Algorithm should be SHA-512", "SHA-512", digest1.getAlgorithm());

        // Obtain a second digest instance and ensure it is a separate object
        MessageDigest digest2 = EncryptionUtilities.getSHA512Digest();
        assertNotNull("Second digest instance should not be null", digest2);
        assertEquals("Algorithm should be SHA-512", "SHA-512", digest2.getAlgorithm());
        assertNotSame("Two calls should return distinct MessageDigest objects", digest1, digest2);

        // Verify that the digest can actually compute a SHA‑512 hash.
        // Use a known input and compare the result with the value produced by the same digest.
        byte[] input = "JUnitTest".getBytes();
        byte[] expected = digest1.digest(input);
        // Reset the digest to compute again on a fresh instance
        MessageDigest freshDigest = EncryptionUtilities.getSHA512Digest();
        byte[] actual = freshDigest.digest(input);
        assertArrayEquals("SHA‑512 hash of the same input should be identical", expected, actual);
    }
}
