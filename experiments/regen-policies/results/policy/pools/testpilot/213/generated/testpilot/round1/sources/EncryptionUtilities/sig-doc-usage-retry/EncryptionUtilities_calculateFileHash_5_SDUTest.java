package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link EncryptionUtilities#calculateFileHash(java.nio.channels.FileChannel, java.security.MessageDigest)}.
 */
public class EncryptionUtilities_calculateFileHash_5_SDUTest {

    /**
     * Verifies that {@code calculateFileHash} returns the correct SHA‑256 hash for a known file.
     */
    @Test
    public void testCalculateFileHash() throws IOException, NoSuchAlgorithmException {
        // Arrange: create a temporary file with deterministic content
        Path tempFile = Files.createTempFile("hash-test", ".txt");
        byte[] content = "The quick brown fox jumps over the lazy dog".getBytes(StandardCharsets.UTF_8);
        Files.write(tempFile, content);

        // Expected hash calculated directly with MessageDigest
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        byte[] expectedBytes = md.digest(content);
        String expectedHex = toHex(expectedBytes);

        // Act: compute the hash using the method under test
        try (FileChannel channel = FileChannel.open(tempFile, StandardOpenOption.READ)) {
            MessageDigest digestForMethod = MessageDigest.getInstance("SHA-256");
            String actualHex = EncryptionUtilities.calculateFileHash(channel, digestForMethod);

            // Normalize the actual result to lower‑case to match the expected format
            actualHex = actualHex.toLowerCase();

            // Assert: the hashes must match
            assertEquals("Hash computed by calculateFileHash should match the expected SHA‑256 value",
                         expectedHex, actualHex);
        } finally {
            // Cleanup
            Files.deleteIfExists(tempFile);
        }
    }

    // Helper to convert a byte array to a lower‑case hexadecimal string
    private static String toHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(Character.forDigit((b >> 4) & 0xF, 16));
            sb.append(Character.forDigit(b & 0xF, 16));
        }
        return sb.toString();
    }
}
