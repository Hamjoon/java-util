package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.nio.charset.StandardCharsets;

public class EncryptionUtilities_getSHA512Digest_14_STest {

    @Test
    public void testGetSHA512Digest() throws NoSuchAlgorithmException {
        // Obtain the MessageDigest from the utility method
        MessageDigest utilDigest = EncryptionUtilities.getSHA512Digest();
        assertNotNull("Utility method returned null", utilDigest);
        assertEquals("Algorithm name should be SHA-512", "SHA-512", utilDigest.getAlgorithm());

        // Obtain a standard MessageDigest instance for comparison
        MessageDigest stdDigest = MessageDigest.getInstance("SHA-512");
        assertNotNull("Standard MessageDigest instance is null", stdDigest);
        assertEquals("Standard algorithm name should be SHA-512", "SHA-512", stdDigest.getAlgorithm());

        // Prepare test data
        byte[] data = "OpenAI".getBytes(StandardCharsets.UTF_8);

        // Compute digests using both instances
        byte[] utilResult = utilDigest.digest(data);
        byte[] stdResult = stdDigest.digest(data);

        // Verify that both digests are identical
        assertArrayEquals("Digest produced by utility does not match standard SHA-512 digest", stdResult, utilResult);

        // Ensure that subsequent calls return a new, independent MessageDigest instance
        MessageDigest anotherUtilDigest = EncryptionUtilities.getSHA512Digest();
        assertNotSame("Subsequent calls should return a new MessageDigest instance", utilDigest, anotherUtilDigest);
        assertEquals("Algorithm of the new instance should still be SHA-512", "SHA-512", anotherUtilDigest.getAlgorithm());
    }
}
