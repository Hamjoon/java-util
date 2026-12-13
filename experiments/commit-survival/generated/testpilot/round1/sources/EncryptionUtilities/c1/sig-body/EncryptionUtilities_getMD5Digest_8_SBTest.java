package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link EncryptionUtilities#getMD5Digest()}.
 */
public class EncryptionUtilities_getMD5Digest_8_SBTest {

    @Test
    public void testGetMD5Digest() throws Exception {
        // First call – should return a non‑null MessageDigest for MD5
        MessageDigest md1 = EncryptionUtilities.getMD5Digest();
        assertNotNull("First MD5 MessageDigest should not be null", md1);
        assertEquals("Algorithm name should be MD5", "MD5", md1.getAlgorithm());

        // Second call – should return a different instance (MessageDigest is not a singleton)
        MessageDigest md2 = EncryptionUtilities.getMD5Digest();
        assertNotNull("Second MD5 MessageDigest should not be null", md2);
        assertEquals("Algorithm name should be MD5", "MD5", md2.getAlgorithm());
        assertNotSame("Two calls should return distinct MessageDigest objects", md1, md2);

        // Verify that the digest produced matches the known MD5 hash of the string "test"
        byte[] input = "test".getBytes(StandardCharsets.UTF_8);
        md1.update(input);
        byte[] actualDigest = md1.digest();

        String expectedHex = "098f6bcd4621d373cade4e832627b4f6"; // MD5("test")
        String actualHex = bytesToHex(actualDigest);
        assertEquals("MD5 digest of \"test\" should match expected value", expectedHex, actualHex);
    }

    /**
     * Helper that converts a byte array to a lower‑case hexadecimal string.
     */
    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(Character.forDigit((b >> 4) & 0xF, 16));
            sb.append(Character.forDigit(b & 0xF, 16));
        }
        return sb.toString();
    }
}
