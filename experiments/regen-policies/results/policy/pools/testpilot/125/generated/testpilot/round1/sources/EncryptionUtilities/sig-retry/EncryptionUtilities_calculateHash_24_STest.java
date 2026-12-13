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
public class EncryptionUtilities_calculateHash_24_STest {

    @Test
    public void testCalculateHash() throws NoSuchAlgorithmException {
        // Arrange: known input and algorithm
        byte[] input = "The quick brown fox jumps over the lazy dog".getBytes(StandardCharsets.UTF_8);
        MessageDigest md = MessageDigest.getInstance("SHA-256");

        // Act: use the utility method (convert result to lower‑case to match expected format)
        String actualHash = EncryptionUtilities.calculateHash(md, input).toLowerCase();

        // Compute the expected hash using the same algorithm directly
        byte[] expectedBytes = MessageDigest.getInstance("SHA-256").digest(input);
        StringBuilder sb = new StringBuilder(expectedBytes.length * 2);
        for (byte b : expectedBytes) {
            sb.append(String.format("%02x", b));
        }
        String expectedHash = sb.toString();

        // Assert: the utility method must return the exact same hex string (case‑insensitive)
        assertEquals("Hash produced by EncryptionUtilities.calculateHash does not match expected SHA‑256 value",
                     expectedHash, actualHash);
    }
}
