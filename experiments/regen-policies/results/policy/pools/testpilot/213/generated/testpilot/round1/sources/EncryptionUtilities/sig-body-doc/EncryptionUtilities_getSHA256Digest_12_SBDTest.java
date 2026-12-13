package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link EncryptionUtilities#getSHA256Digest()}.
 */
public class EncryptionUtilities_getSHA256Digest_12_SBDTest {

    @Test
    public void testGetSHA256Digest() throws Exception {
        // Obtain the SHA‑256 MessageDigest from the utility class
        MessageDigest md = EncryptionUtilities.getSHA256Digest();

        // Basic sanity checks
        assertNotNull("Digest should not be null", md);
        assertEquals("Algorithm name should be SHA-256", "SHA-256", md.getAlgorithm());

        // Verify that the digest produces the correct SHA‑256 hash for a known input
        byte[] result = md.digest("test".getBytes(StandardCharsets.UTF_8));
        String hexResult = bytesToHex(result);
        String expected = "9f86d081884c7d659a2feaa0c55ad015a3bf4f1b2b0b822cd15d6c15b0f00a08";

        assertEquals("SHA‑256 hash of \"test\" does not match expected value", expected, hexResult);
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
