package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link EncryptionUtilities#fastSHA256(File)}.
 */
public class EncryptionUtilities_fastSHA256_3_SBDTest {

    @Test
    public void testFastSHA256() throws IOException, NoSuchAlgorithmException {
        // ----- 1. Verify correct hash for a real file -----
        // Create a temporary file with known content.
        Path tempPath = Files.createTempFile("fastSHA256Test", ".txt");
        File tempFile = tempPath.toFile();
        try {
            byte[] content = "The quick brown fox jumps over the lazy dog".getBytes(StandardCharsets.UTF_8);
            Files.write(tempPath, content);

            // Compute expected SHA‑256 using the JDK MessageDigest.
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(content);
            StringBuilder sb = new StringBuilder(digest.length * 2);
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            String expectedHash = sb.toString();

            // Call the method under test.
            String actualHash = EncryptionUtilities.fastSHA256(tempFile);
            // The implementation may return upper‑case hex; normalise to lower‑case for comparison.
            if (actualHash != null) {
                actualHash = actualHash.toLowerCase();
            }

            // Assert that the hashes match.
            assertEquals("SHA‑256 hash of the temporary file should match the JDK calculation",
                         expectedHash, actualHash);
        } finally {
            // Clean up the temporary file.
            Files.deleteIfExists(tempPath);
        }

        // ----- 2. Verify that a non‑existent file returns null -----
        File missingFile = new File("this_file_should_not_exist_1234567890.tmp");
        // Ensure the file truly does not exist.
        assertFalse("Test precondition failed: file unexpectedly exists", missingFile.exists());

        String resultForMissing = EncryptionUtilities.fastSHA256(missingFile);
        assertNull("fastSHA256 should return null for a file that cannot be read", resultForMissing);
    }
}
