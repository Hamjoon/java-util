package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link EncryptionUtilities#calculateHash(MessageDigest, byte[])}.
 */
public class EncryptionUtilities_calculateHash_24_SDTest {

    @Test
    public void testCalculateHash() throws NoSuchAlgorithmException {
        // Arrange: known input and algorithm
        byte[] input = "The quick brown fox jumps over the lazy dog".getBytes(StandardCharsets.UTF_8);
        MessageDigest md = MessageDigest.getInstance("SHA-256");

        // Act: compute expected hash using the MessageDigest directly
        md.update(input);
        byte[] expectedBytes = md.digest();
        String expectedHex = bytesToHex(expectedBytes);

        // Reset the MessageDigest for the method under test
        MessageDigest mdForMethod = MessageDigest.getInstance("SHA-256");

        // Act: invoke the method under test
        String actualHex = EncryptionUtilities.calculateHash(mdForMethod, input);

        // Assert: the returned hex string matches the expected value (case‑insensitive)
        assertEquals("Hash strings should be identical", expectedHex.toLowerCase(), actualHex.toLowerCase());
    }

    // Helper to convert a byte array to a hex string (lower‑case)
    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(Character.forDigit((b >> 4) & 0xF, 16));
            sb.append(Character.forDigit(b & 0xF, 16));
        }
        return sb.toString();
    }
}
