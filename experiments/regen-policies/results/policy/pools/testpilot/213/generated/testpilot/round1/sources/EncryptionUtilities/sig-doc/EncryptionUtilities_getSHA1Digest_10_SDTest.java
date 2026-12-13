package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.security.MessageDigest;

/**
 * Tests for {@link EncryptionUtilities#getSHA1Digest()}.
 */
public class EncryptionUtilities_getSHA1Digest_10_SDTest {

    @Test
    public void testGetSHA1Digest() throws Exception {
        // Obtain the SHA‑1 MessageDigest instance
        MessageDigest md = EncryptionUtilities.getSHA1Digest();

        // Verify that the instance is not null and configured for SHA‑1
        assertNotNull("Digest should not be null", md);
        assertEquals("Digest algorithm should be SHA-1", "SHA-1", md.getAlgorithm());

        // Compute the SHA‑1 hash of the known string "abc"
        byte[] input = "abc".getBytes("UTF-8");
        byte[] actualDigest = md.digest(input);

        // Expected SHA‑1 hash for "abc"
        String expectedHex = "a9993e364706816aba3e25717850c26c9cd0d89d";

        // Convert the actual digest to a hex string
        String actualHex = toHex(actualDigest).toLowerCase();

        // Verify the computed hash matches the expected value
        assertEquals("SHA-1 digest of \"abc\" should match known value", expectedHex, actualHex);
    }

    // Helper method to convert a byte array to a hex string
    private static String toHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }
}
