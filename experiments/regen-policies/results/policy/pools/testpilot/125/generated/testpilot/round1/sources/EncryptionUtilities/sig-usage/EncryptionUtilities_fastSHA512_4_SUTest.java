package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;

/**
 * Tests for {@link EncryptionUtilities#fastSHA512(File)}.
 */
public class EncryptionUtilities_fastSHA512_4_SUTest {

    @Test
    public void testFastSHA512() throws Exception {
        // Arrange: create a temporary file with known content
        Path tempPath = Files.createTempFile("fastSHA512Test", ".txt");
        try {
            String content = "The quick brown fox jumps over the lazy dog";
            Files.write(tempPath, content.getBytes(StandardCharsets.UTF_8));
            File tempFile = tempPath.toFile();

            // Compute the expected SHA‑512 hash using the JDK MessageDigest
            MessageDigest md = MessageDigest.getInstance("SHA-512");
            byte[] expectedBytes = md.digest(content.getBytes(StandardCharsets.UTF_8));
            String expectedHash = bytesToHex(expectedBytes);

            // Act: invoke the method under test
            String actualHash = EncryptionUtilities.fastSHA512(tempFile);

            // Assert: the hashes must match exactly (lower‑case hex)
            assertEquals("SHA‑512 hash mismatch", expectedHash, actualHash);
        } finally {
            // Clean up the temporary file
            Files.deleteIfExists(tempPath);
        }
    }

    // Helper to convert a byte array to a lower‑case hex string
    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }
}
