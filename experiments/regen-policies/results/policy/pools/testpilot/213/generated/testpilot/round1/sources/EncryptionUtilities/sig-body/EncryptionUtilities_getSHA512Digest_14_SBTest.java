package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;

public class EncryptionUtilities_getSHA512Digest_14_SBTest {

    @Test
    public void testGetSHA512Digest() throws NoSuchAlgorithmException {
        // Obtain the MessageDigest instance via the utility method
        MessageDigest utilDigest = EncryptionUtilities.getSHA512Digest();
        assertNotNull("Utility method returned null", utilDigest);
        assertEquals("Algorithm name should be SHA-512", "SHA-512", utilDigest.getAlgorithm());

        // Obtain a reference MessageDigest directly from the JDK
        MessageDigest jdkDigest = MessageDigest.getInstance("SHA-512");
        assertNotNull("JDK MessageDigest.getInstance returned null", jdkDigest);
        assertEquals("Reference digest algorithm should be SHA-512", "SHA-512", jdkDigest.getAlgorithm());

        // Prepare test data
        byte[] data = "The quick brown fox jumps over the lazy dog".getBytes();

        // Compute digests using both instances
        byte[] utilHash = utilDigest.digest(data);
        byte[] jdkHash = jdkDigest.digest(data);

        // Verify that both digests are identical
        assertTrue("Digest produced by utility does not match JDK digest",
                Arrays.equals(utilHash, jdkHash));

        // Verify the length of a SHA‑512 hash (64 bytes)
        assertEquals("SHA-512 hash length should be 64 bytes", 64, utilHash.length);
    }
}
