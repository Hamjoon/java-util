package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Tests for {@link EncryptionUtilities#calculateSHA512Hash(byte[])}.
 */
public class EncryptionUtilities_calculateSHA512Hash_13_SUTest {

    @Test
    public void testCalculateSHA512Hash() throws NoSuchAlgorithmException {
        // Arrange: known input and its SHA‑512 hash (hex, upper‑case to match the implementation)
        byte[] input = "The quick brown fox jumps over the lazy dog".getBytes(StandardCharsets.UTF_8);

        MessageDigest md = MessageDigest.getInstance("SHA-512");
        byte[] expectedBytes = md.digest(input);
        String expectedHex = toHex(expectedBytes);   // will be upper‑case

        // Act: call the method under test
        String actualHex = EncryptionUtilities.calculateSHA512Hash(input);

        // Assert: the returned hex string matches the expected value
        assertEquals("SHA‑512 hash does not match the expected value", expectedHex, actualHex);
    }

    // Helper to convert a byte array to an upper‑case hex string
    private static String toHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(Character.forDigit((b >> 4) & 0xF, 16));
            sb.append(Character.forDigit(b & 0xF, 16));
        }
        // Convert to upper‑case because EncryptionUtilities returns upper‑case hex
        return sb.toString().toUpperCase();
    }
}
