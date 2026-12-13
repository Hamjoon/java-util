package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.util.Formatter;

public class EncryptionUtilities_fastSHA256_3_SBUTest {

    @Test
    public void testFastSHA256() throws Exception {
        // ----- Part 1: verify correct hash for a real file -----
        File tempFile = File.createTempFile("sha256-test", ".txt");
        try {
            // Write known content
            byte[] content = "The quick brown fox jumps over the lazy dog".getBytes("UTF-8");
            try (FileOutputStream out = new FileOutputStream(tempFile)) {
                out.write(content);
            }

            // Compute expected SHA‑256 using JDK MessageDigest
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] expectedBytes = md.digest(Files.readAllBytes(tempFile.toPath()));
            String expectedHash = toHexString(expectedBytes);

            // Call the method under test
            String actualHash = EncryptionUtilities.fastSHA256(tempFile);

            // Verify the hash matches (case‑insensitive)
            assertNotNull("Hash should not be null for existing file", actualHash);
            assertEquals("SHA‑256 hash does not match expected value",
                    expectedHash.toLowerCase(),
                    actualHash.toLowerCase());
        } finally {
            // Clean up
            tempFile.delete();
        }

        // ----- Part 2: verify handling of a non‑existent file -----
        File missing = new File("nonexistent_file_12345.tmp");
        // Ensure the file truly does not exist
        if (missing.exists()) {
            missing.delete();
        }
        String missingHash = EncryptionUtilities.fastSHA256(missing);
        assertNull("Hash should be null when the file does not exist", missingHash);
    }

    // Helper to convert a byte array to a lower‑case hex string
    private static String toHexString(byte[] bytes) {
        try (Formatter formatter = new Formatter()) {
            for (byte b : bytes) {
                formatter.format("%02x", b);
            }
            return formatter.toString();
        }
    }
}
