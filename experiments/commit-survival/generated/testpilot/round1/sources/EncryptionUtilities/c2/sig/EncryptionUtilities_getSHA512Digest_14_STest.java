package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;

public class EncryptionUtilities_getSHA512Digest_14_STest {

    @Test
    public void testGetSHA512Digest() throws Exception {
        // Obtain two separate MessageDigest instances
        MessageDigest md1 = EncryptionUtilities.getSHA512Digest();
        MessageDigest md2 = EncryptionUtilities.getSHA512Digest();

        // Basic sanity checks
        assertNotNull("Digest instance should not be null", md1);
        assertNotNull("Second digest instance should not be null", md2);
        assertEquals("Algorithm name must be SHA-512", "SHA-512", md1.getAlgorithm());
        assertEquals("Algorithm name must be SHA-512", "SHA-512", md2.getAlgorithm());
        assertNotSame("Two calls should return distinct MessageDigest objects", md1, md2);

        // Verify that both digests produce the same result for the same input
        byte[] input = "OpenAI".getBytes(StandardCharsets.UTF_8);
        byte[] digest1 = md1.digest(input);
        byte[] digest2 = md2.digest(input);
        assertArrayEquals("Digests of identical input must match", digest1, digest2);

        // Verify that resetting the digest yields the same result again
        md1.reset();
        byte[] digest1Again = md1.digest(input);
        assertArrayEquals("Digest after reset must match original digest", digest1, digest1Again);
    }
}
