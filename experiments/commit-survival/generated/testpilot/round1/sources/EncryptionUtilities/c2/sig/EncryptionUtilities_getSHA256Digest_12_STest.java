package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link EncryptionUtilities#getSHA256Digest()}.
 */
public class EncryptionUtilities_getSHA256Digest_12_STest {

    @Test
    public void testGetSHA256Digest() throws Exception {
        // First call – verify non‑null and correct algorithm
        MessageDigest md1 = EncryptionUtilities.getSHA256Digest();
        assertNotNull("MessageDigest should not be null", md1);
        assertEquals("Algorithm should be SHA-256", "SHA-256", md1.getAlgorithm());

        // Compute digest of a known string and compare with the expected value
        byte[] data = "test".getBytes(StandardCharsets.UTF_8);
        byte[] result = md1.digest(data);
        String hexResult = bytesToHex(result);
        String expectedHex = "9f86d081884c7d659a2feaa0c55ad015a3bf4f1b2b0b822cd15d6c15b0f00a08";
        assertEquals("SHA‑256 digest does not match expected value", expectedHex, hexResult.toLowerCase());

        // Second call – ensure a new instance is returned (MessageDigest is not guaranteed to be a singleton)
        MessageDigest md2 = EncryptionUtilities.getSHA256Digest();
        assertNotNull("Second MessageDigest should not be null", md2);
        assertNotSame("Each call should return a distinct MessageDigest instance", md1, md2);
        assertEquals("Algorithm of second instance should also be SHA-256", "SHA-256", md2.getAlgorithm());
    }

    // Helper to convert a byte array to a hex string
    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(Character.forDigit((b >> 4) & 0xF, 16));
            sb.append(Character.forDigit(b & 0xF, 16));
        }
        return sb.toString();
    }
}
