package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Tests for {@link EncryptionUtilities#calculateSHA256Hash(byte[])}.
 */
public class EncryptionUtilities_calculateSHA256Hash_11_SBUTest {

    @Test
    public void testCalculateSHA256Hash() throws NoSuchAlgorithmException {
        // Arrange: known input and its expected SHA‑256 hash (hex, upper‑case to match the implementation)
        byte[] input = "hello".getBytes(StandardCharsets.UTF_8);
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        byte[] expectedBytes = md.digest(input);
        StringBuilder sb = new StringBuilder(expectedBytes.length * 2);
        for (byte b : expectedBytes) {
            sb.append(String.format("%02X", b)); // upper‑case hex
        }
        String expectedHash = sb.toString();

        // Act: call the method under test
        String actualHash = EncryptionUtilities.calculateSHA256Hash(input);

        // Assert: the returned hash matches the expected value
        assertEquals("SHA‑256 hash does not match the expected value", expectedHash, actualHash);
    }
}
