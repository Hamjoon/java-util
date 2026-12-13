package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.security.MessageDigest;

/**
 * Tests for {@link EncryptionUtilities#fastMD5(java.io.File)}.
 */
public class EncryptionUtilities_fastMD5_1_STest {

    @Test
    public void testFastMD5() throws Exception {
        // Arrange: create a temporary file with known content
        File tempFile = File.createTempFile("fastMD5Test", ".txt");
        try {
            String content = "The quick brown fox jumps over the lazy dog";
            try (FileWriter writer = new FileWriter(tempFile)) {
                writer.write(content);
            }

            // Compute the expected MD5 using the standard MessageDigest API
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] digest = md.digest(Files.readAllBytes(tempFile.toPath()));
            StringBuilder sb = new StringBuilder(32);
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            String expectedMD5 = sb.toString();

            // Act: invoke the method under test
            String actualMD5 = EncryptionUtilities.fastMD5(tempFile);

            // Assert: the fastMD5 result must match the expected value (case‑insensitive)
            assertNotNull("fastMD5 should not return null for an existing file", actualMD5);
            assertEquals("MD5 hash does not match the expected value", expectedMD5, actualMD5.toLowerCase());
        } finally {
            // Clean up the temporary file
            tempFile.delete();
        }
    }
}
