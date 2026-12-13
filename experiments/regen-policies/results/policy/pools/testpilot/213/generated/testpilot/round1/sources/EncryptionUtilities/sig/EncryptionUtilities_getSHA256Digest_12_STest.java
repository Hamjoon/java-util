package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;

public class EncryptionUtilities_getSHA256Digest_12_STest {

    @Test
    public void testGetSHA256Digest() {
        // First call – verify non‑null and correct algorithm name
        MessageDigest md1 = EncryptionUtilities.getSHA256Digest();
        assertNotNull("Digest should not be null", md1);
        assertEquals("Algorithm should be SHA-256", "SHA-256", md1.getAlgorithm());

        // Second call – should be a distinct instance
        MessageDigest md2 = EncryptionUtilities.getSHA256Digest();
        assertNotSame("Each call should return a new MessageDigest instance", md1, md2);

        // Verify the digest output for a known input
        byte[] data = "test".getBytes(StandardCharsets.UTF_8);
        byte[] actual = md1.digest(data);
        byte[] expected = hexStringToByteArray(
                "9f86d081884c7d659a2feaa0c55ad015a3bf4f1b2b0b822cd15d6c15b0f00a08");
        assertArrayEquals("SHA-256 digest of 'test' does not match expected value", expected, actual);
    }

    // Helper to convert a hex string to a byte array
    private static byte[] hexStringToByteArray(String s) {
        int len = s.length();
        byte[] data = new byte[len / 2];
        for (int i = 0; i < len; i += 2) {
            data[i / 2] = (byte) ((Character.digit(s.charAt(i), 16) << 4)
                                 + Character.digit(s.charAt(i + 1), 16));
        }
        return data;
    }
}
