package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Tests for {@link EncryptionUtilities#calculateFileHash(java.nio.channels.FileChannel, java.security.MessageDigest)}.
 */
public class EncryptionUtilities_calculateFileHash_5_STest {

    @Test
    public void testCalculateFileHash() throws IOException, NoSuchAlgorithmException {
        // Arrange: create a temporary file with known content
        Path tempFile = Files.createTempFile("hash-test", ".txt");
        byte[] content = "The quick brown fox jumps over the lazy dog".getBytes("UTF-8");
        Files.write(tempFile, content, StandardOpenOption.WRITE);

        // Compute the expected hash directly using MessageDigest
        MessageDigest mdExpected = MessageDigest.getInstance("SHA-256");
        mdExpected.update(content);
        // EncryptionUtilities returns the hash in upper‑case hex, so we normalise the expected value accordingly
        String expectedHash = toHex(mdExpected.digest()).toUpperCase();

        // Act: compute the hash via the utility method
        MessageDigest mdActual = MessageDigest.getInstance("SHA-256");
        try (FileChannel channel = FileChannel.open(tempFile, StandardOpenOption.READ)) {
            String actualHash = EncryptionUtilities.calculateFileHash(channel, mdActual);
            // Assert: the hashes must match
            assertEquals("Hash computed by EncryptionUtilities does not match expected value",
                         expectedHash, actualHash);
        } finally {
            // Clean up the temporary file
            Files.deleteIfExists(tempFile);
        }
    }

    // Helper to convert a byte array to a hex string (lower‑case)
    private static String toHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(Character.forDigit((b >> 4) & 0xF, 16));
            sb.append(Character.forDigit(b & 0xF, 16));
        }
        return sb.toString();
    }
}
