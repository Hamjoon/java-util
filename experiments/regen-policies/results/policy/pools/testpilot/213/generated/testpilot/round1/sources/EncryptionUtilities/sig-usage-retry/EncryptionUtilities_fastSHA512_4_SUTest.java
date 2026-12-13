package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link EncryptionUtilities#fastSHA512(File)}.
 */
public class EncryptionUtilities_fastSHA512_4_SUTest {

    @Test
    public void testFastSHA512() throws Exception {
        // Arrange: create a temporary file with known content
        Path tempPath = Files.createTempFile("sha512_test_", ".txt");
        byte[] content = "The quick brown fox jumps over the lazy dog".getBytes(StandardCharsets.UTF_8);
        Files.write(tempPath, content);
        File tempFile = tempPath.toFile();

        try {
            // Compute the expected SHA‑512 hash using the JDK MessageDigest
            MessageDigest md = MessageDigest.getInstance("SHA-512");
            byte[] expectedBytes = md.digest(content);
            StringBuilder sb = new StringBuilder(expectedBytes.length * 2);
            for (byte b : expectedBytes) {
                sb.append(String.format("%02x", b));
            }
            String expectedHash = sb.toString();

            // Act: invoke the method under test
            String actualHash = EncryptionUtilities.fastSHA512(tempFile);

            // The implementation returns an upper‑case hex string; normalise both sides to lower case
            assertEquals("fastSHA512(File) should return the correct SHA‑512 hex string",
                         expectedHash, actualHash.toLowerCase());

        } finally {
            // Clean up the temporary file even if the test fails
            Files.deleteIfExists(tempPath);
        }
    }
}
