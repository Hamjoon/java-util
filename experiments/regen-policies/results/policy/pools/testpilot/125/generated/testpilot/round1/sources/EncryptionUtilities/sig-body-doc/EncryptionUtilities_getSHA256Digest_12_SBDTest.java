package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Tests for {@link EncryptionUtilities#getSHA256Digest()}.
 */
public class EncryptionUtilities_getSHA256Digest_12_SBDTest {

    @Test
    public void testGetSHA256Digest() throws NoSuchAlgorithmException {
        // Obtain the MessageDigest instance from the utility class
        MessageDigest md = EncryptionUtilities.getSHA256Digest();

        // Verify that the returned instance is not null
        assertNotNull("Digest should not be null", md);

        // Verify that the algorithm name is exactly SHA-256
        assertEquals("Algorithm name should be SHA-256", "SHA-256", md.getAlgorithm());

        // Compute the SHA‑256 hash of a known string and compare with the expected value
        String input = "test";
        byte[] actualBytes = md.digest(input.getBytes(java.nio.charset.StandardCharsets.UTF_8));
        String actualHex = bytesToHex(actualBytes);

        // Expected SHA‑256 hash for the string "test"
        String expectedHex = "9f86d081884c7d659a2feaa0c55ad015a3bf4f1b2b0b822cd15d6c15b0f00a08";

        assertEquals("SHA‑256 digest does not match expected value", expectedHex, actualHex);
    }

    // Helper method to convert a byte array to a lower‑case hex string
    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(Character.forDigit((b >> 4) & 0xF, 16));
            sb.append(Character.forDigit(b & 0xF, 16));
        }
        return sb.toString();
    }
}
