package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Tests for {@link EncryptionUtilities#fastSHA256(java.io.File)}.
 */
public class EncryptionUtilities_fastSHA256_3_SBTest {

    @Test
    public void testFastSHA256() throws IOException, NoSuchAlgorithmException {
        // ----- Part 1: verify correct hash for a known file -----
        // Create a temporary file with deterministic content.
        File tempFile = Files.createTempFile("fastSHA256Test", ".txt").toFile();
        try {
            String content = "The quick brown fox jumps over the lazy dog";
            try (FileWriter writer = new FileWriter(tempFile)) {
                writer.write(content);
            }

            // Compute expected SHA‑256 using JDK MessageDigest.
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] expectedBytes = md.digest(content.getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder(expectedBytes.length * 2);
            for (byte b : expectedBytes) {
                sb.append(String.format("%02x", b));
            }
            String expectedHash = sb.toString();

            // Call the method under test.
            String actualHash = EncryptionUtilities.fastSHA256(tempFile);

            // Verify the hash matches (case‑insensitive, as the implementation may return upper‑case).
            assertEquals("SHA‑256 hash should match the expected value",
                         expectedHash,
                         actualHash != null ? actualHash.toLowerCase() : null);
        } finally {
            // Ensure the temporary file is deleted even if the test fails.
            tempFile.delete();
        }

        // ----- Part 2: verify null is returned for a non‑existent file -----
        File nonExistent = new File(tempFile.getParentFile(), "definitelyDoesNotExist.tmp");
        // Ensure the file truly does not exist.
        assertFalse("Test precondition: file must not exist", nonExistent.exists());

        String result = EncryptionUtilities.fastSHA256(nonExistent);
        assertNull("fastSHA256 should return null when the file cannot be read", result);
    }
}
