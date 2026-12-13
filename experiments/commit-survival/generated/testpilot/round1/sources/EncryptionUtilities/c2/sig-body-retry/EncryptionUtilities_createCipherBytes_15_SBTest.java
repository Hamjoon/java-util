package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;

public class EncryptionUtilities_createCipherBytes_15_SBTest {

    @Test
    public void testCreateCipherBytes() throws NoSuchAlgorithmException {
        // Arrange
        String key = "mySecretKey123";
        int bitsNeeded = 64; // 8 bytes -> 8 hex characters

        // Compute expected value using the same algorithm steps but without calling the method under test.
        // EncryptionUtilities.createCipherBytes returns the MD5 hash as an **upper‑case** hex string,
        // so we must build the expected string in upper case as well.
        MessageDigest md = MessageDigest.getInstance("MD5");
        byte[] md5Bytes = md.digest(key.getBytes(StandardCharsets.UTF_8));

        // Convert MD5 bytes to an upper‑case hex string
        StringBuilder hex = new StringBuilder(md5Bytes.length * 2);
        for (byte b : md5Bytes) {
            hex.append(String.format("%02X", b));   // upper‑case hex
        }
        String md5Hex = hex.toString();

        // Take the required substring and turn it into UTF‑8 bytes
        String expectedSubstring = md5Hex.substring(0, bitsNeeded / 8);
        byte[] expected = expectedSubstring.getBytes(StandardCharsets.UTF_8);

        // Act
        byte[] actual = EncryptionUtilities.createCipherBytes(key, bitsNeeded);

        // Assert
        assertArrayEquals("Cipher bytes should match the expected MD5‑derived bytes", expected, actual);

        // Additional sanity checks
        // 1. Length must equal bitsNeeded/8
        assertEquals("Length of result should be bitsNeeded/8", bitsNeeded / 8, actual.length);

        // 2. Zero bitsNeeded returns an empty array
        assertArrayEquals("Zero bitsNeeded should yield empty array",
                new byte[0],
                EncryptionUtilities.createCipherBytes(key, 0));

        // 3. Different key produces different output
        byte[] different = EncryptionUtilities.createCipherBytes("differentKey", bitsNeeded);
        assertFalse("Different key should not produce the same cipher bytes",
                Arrays.equals(actual, different));
    }
}
