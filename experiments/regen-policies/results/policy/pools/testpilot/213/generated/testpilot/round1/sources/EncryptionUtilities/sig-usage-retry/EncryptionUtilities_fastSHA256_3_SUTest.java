package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.Formatter;
import java.nio.charset.StandardCharsets;

public class EncryptionUtilities_fastSHA256_3_SUTest {

    @Test
    public void testFastSHA256() throws Exception {
        // Arrange – create a temporary file with known content
        Path tempPath = Files.createTempFile("sha256-test", ".txt");
        File tempFile = tempPath.toFile();
        try {
            String content = "The quick brown fox jumps over the lazy dog";
            Files.write(tempPath, content.getBytes(StandardCharsets.UTF_8));

            // Compute the expected SHA‑256 hash using the JDK MessageDigest
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] expectedBytes = md.digest(content.getBytes(StandardCharsets.UTF_8));
            // EncryptionUtilities.fastSHA256 returns an upper‑case hex string,
            // so we convert the expected value to upper‑case as well.
            String expectedHash = bytesToHex(expectedBytes).toUpperCase();

            // Act – invoke the method under test
            String actualHash = EncryptionUtilities.fastSHA256(tempFile);

            // Assert – the hashes must match exactly (upper‑case hex)
            assertEquals("SHA‑256 hash of the file does not match the expected value",
                         expectedHash, actualHash);
        } finally {
            // Clean up the temporary file
            try {
                Files.deleteIfExists(tempPath);
            } catch (IOException ignored) {
            }
        }
    }

    // Helper to convert a byte array to a lower‑case hex string
    private static String bytesToHex(byte[] bytes) {
        try (Formatter formatter = new Formatter()) {
            for (byte b : bytes) {
                formatter.format("%02x", b);
            }
            return formatter.toString();
        }
    }
}
