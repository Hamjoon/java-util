package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link EncryptionUtilities#getSHA256Digest()}.
 */
public class EncryptionUtilities_getSHA256Digest_12_SBTest {

    @Test
    public void testGetSHA256Digest() throws Exception {
        // Obtain the first MessageDigest instance
        MessageDigest md1 = EncryptionUtilities.getSHA256Digest();
        assertNotNull("Digest should not be null", md1);
        assertEquals("Algorithm name must be SHA-256", "SHA-256", md1.getAlgorithm());

        // Compute the SHA‑256 of the string "test"
        byte[] input = "test".getBytes(StandardCharsets.UTF_8);
        md1.update(input);
        byte[] actualHash = md1.digest();

        // Expected SHA‑256 hash for "test"
        byte[] expectedHash = hexStringToByteArray(
                "9F86D081884C7D659A2FEAA0C55AD015A3BF4F1B2B0B822CD15D6C15B0F00A08");

        assertArrayEquals("SHA‑256 hash does not match the known value", expectedHash, actualHash);

        // Obtain a second instance and verify it is a distinct object but behaves the same
        MessageDigest md2 = EncryptionUtilities.getSHA256Digest();
        assertNotNull("Second digest should not be null", md2);
        assertEquals("Algorithm name must be SHA-256", "SHA-256", md2.getAlgorithm());
        assertNotSame("Each call should return a new MessageDigest instance", md1, md2);

        // Verify the second instance also produces the correct hash
        md2.update(input);
        byte[] actualHash2 = md2.digest();
        assertArrayEquals("Second digest produced an incorrect hash", expectedHash, actualHash2);
    }

    /**
     * Helper that converts a hex string (optionally containing upper‑ or lower‑case letters)
     * into a byte array.
     */
    private static byte[] hexStringToByteArray(String s) {
        int len = s.length();
        if (len % 2 != 0) {
            throw new IllegalArgumentException("Hex string must have even length");
        }
        byte[] data = new byte[len / 2];
        for (int i = 0; i < len; i += 2) {
            int hi = Character.digit(s.charAt(i), 16);
            int lo = Character.digit(s.charAt(i + 1), 16);
            if (hi == -1 || lo == -1) {
                throw new IllegalArgumentException("Invalid hex character in: " + s);
            }
            data[i / 2] = (byte) ((hi << 4) + lo);
        }
        return data;
    }
}
