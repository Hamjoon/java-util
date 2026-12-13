package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class EncryptionUtilities_createCipherBytes_15_SBTest {

    @Test
    public void testCreateCipherBytes() throws NoSuchAlgorithmException {
        // Arrange
        String key = "mySecretKey";
        int bitsNeeded = 24; // 3 bytes expected

        // Act
        byte[] actual = EncryptionUtilities.createCipherBytes(key, bitsNeeded);

        // Assert
        assertNotNull("Result should not be null", actual);
        assertEquals("Result length should match bitsNeeded/8", bitsNeeded / 8, actual.length);

        // Compute expected value using the same algorithm as the method under test
        String md5Hex = md5Hex(key.getBytes(StandardCharsets.UTF_8));
        String expectedSubstring = md5Hex.substring(0, bitsNeeded / 8);
        byte[] expected = expectedSubstring.getBytes(StandardCharsets.UTF_8);

        assertArrayEquals("Cipher bytes should match the expected MD5‑derived bytes", expected, actual);
    }

    // Helper that returns the lower‑case hex representation of an MD5 digest
    private static String md5Hex(byte[] data) throws NoSuchAlgorithmException {
        MessageDigest md = MessageDigest.getInstance("MD5");
        byte[] digest = md.digest(data);
        StringBuilder sb = new StringBuilder(digest.length * 2);
        for (byte b : digest) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }
}
