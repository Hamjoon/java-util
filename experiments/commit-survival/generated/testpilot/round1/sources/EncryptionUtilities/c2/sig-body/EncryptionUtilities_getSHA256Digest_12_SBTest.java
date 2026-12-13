package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;

public class EncryptionUtilities_getSHA256Digest_12_SBTest {

    @Test
    public void testGetSHA256Digest() throws Exception {
        // Obtain the MessageDigest instance
        MessageDigest md = EncryptionUtilities.getSHA256Digest();

        // Basic sanity checks
        assertNotNull("Digest should not be null", md);
        assertEquals("Algorithm name should be SHA-256", "SHA-256", md.getAlgorithm());

        // Verify that the digest produces the correct SHA‑256 hash for a known input
        byte[] input = "test".getBytes(StandardCharsets.UTF_8);
        byte[] actualHash = md.digest(input);
        byte[] expectedHash = hexStringToByteArray("9f86d081884c7d659a2feaa0c55ad015a3bf4f1b2b0b822cd15d6c15b0f00a08");

        assertArrayEquals("SHA‑256 hash does not match expected value", expectedHash, actualHash);

        // Ensure that a new call returns a fresh instance (state should be reset)
        MessageDigest md2 = EncryptionUtilities.getSHA256Digest();
        assertNotSame("Each call should return a new MessageDigest instance", md, md2);
        assertArrayEquals("New instance should produce the same hash", expectedHash,
                md2.digest(input));
    }

    // Helper to convert a hex string to a byte array
    private static byte[] hexStringToByteArray(String s) {
        int len = s.length();
        byte[] data = new byte[len / 2];
        for (int i = 0; i < len; i += 2) {
            data[i / 2] = (byte) ((Character.digit(s.charAt(i), 16) << 4)
                                 + Character.digit(s.charAt(i+1), 16));
        }
        return data;
    }
}
