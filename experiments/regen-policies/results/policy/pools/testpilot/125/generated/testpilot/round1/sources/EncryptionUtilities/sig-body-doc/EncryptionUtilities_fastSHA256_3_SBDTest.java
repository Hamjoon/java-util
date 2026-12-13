package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class EncryptionUtilities_fastSHA256_3_SBDTest {

    @Test
    public void testFastSHA256() throws IOException, NoSuchAlgorithmException {
        // ----- Part 1: verify correct hash for a real file -----
        // Create a temporary file with known content
        File tempFile = Files.createTempFile("sha256-test-", ".txt").toFile();
        try {
            byte[] content = "The quick brown fox jumps over the lazy dog".getBytes("UTF-8");
            Files.write(tempFile.toPath(), content);

            // Compute expected SHA‑256 using JDK MessageDigest
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] expectedBytes = md.digest(content);
            String expectedHex = bytesToHex(expectedBytes);

            // Call the method under test
            String actualHex = EncryptionUtilities.fastSHA256(tempFile);

            // Assert that the hashes match
            assertEquals("SHA‑256 hash should match the JDK calculation", expectedHex, actualHex);
        } finally {
            // Clean up the temporary file
            tempFile.delete();
        }

        // ----- Part 2: verify null is returned for a non‑existent file -----
        File missingFile = new File("nonexistent-" + System.nanoTime() + ".tmp");
        assertFalse("File should not exist before test", missingFile.exists());

        String resultForMissing = EncryptionUtilities.fastSHA256(missingFile);
        assertNull("fastSHA256 should return null for a missing file", resultForMissing);
    }

    // Helper to convert a byte array to a lower‑case hex string
    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(Character.forDigit((b >> 4) & 0xF, 16));
            sb.append(Character.forDigit(b & 0xF, 16));
        }
        return sb.toString();
    }
}
