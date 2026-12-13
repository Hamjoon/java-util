package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;

public class EncryptionUtilities_getSHA512Digest_14_SBTest {

    @Test
    public void testGetSHA512Digest() {
        // Obtain two separate MessageDigest instances
        MessageDigest md1 = EncryptionUtilities.getSHA512Digest();
        MessageDigest md2 = EncryptionUtilities.getSHA512Digest();

        // Basic sanity checks
        assertNotNull("Digest instance should not be null", md1);
        assertNotNull("Second digest instance should not be null", md2);
        assertEquals("Algorithm name must be SHA-512", "SHA-512", md1.getAlgorithm());
        assertEquals("Digest length for SHA-512 must be 64 bytes", 64, md1.getDigestLength());

        // The two calls should return distinct objects
        assertNotSame("Two calls should return different MessageDigest objects", md1, md2);

        // Verify that both digests produce identical output for the same input
        byte[] input = "hello".getBytes(StandardCharsets.UTF_8);
        byte[] result1 = md1.digest(input);
        byte[] result2 = md2.digest(input);
        assertArrayEquals("Both digests must produce the same hash for identical input", result1, result2);

        // Verify the length of the produced hash
        assertEquals("SHA-512 hash must be 64 bytes long", 64, result1.length);
    }
}
