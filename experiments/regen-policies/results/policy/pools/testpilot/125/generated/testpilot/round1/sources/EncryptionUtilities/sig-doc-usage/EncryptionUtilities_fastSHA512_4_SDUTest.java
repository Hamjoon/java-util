package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Tests for {@link EncryptionUtilities#fastSHA512(java.io.File)}.
 */
public class EncryptionUtilities_fastSHA512_4_SDUTest {

    @Test
    public void testFastSHA512() throws IOException, NoSuchAlgorithmException {
        // ----- Arrange -------------------------------------------------------
        // Create a temporary file with deterministic content.
        File tempFile = Files.createTempFile("fastSHA512Test", ".txt").toFile();
        try (FileOutputStream out = new FileOutputStream(tempFile)) {
            byte[] data = "The quick brown fox jumps over the lazy dog".getBytes("UTF-8");
            out.write(data);
        }

        // Compute the expected SHA‑512 hash using the JDK MessageDigest.
        MessageDigest md = MessageDigest.getInstance("SHA-512");
        byte[] expectedBytes = md.digest(Files.readAllBytes(tempFile.toPath()));
        StringBuilder sb = new StringBuilder(expectedBytes.length * 2);
        for (byte b : expectedBytes) {
            sb.append(String.format("%02x", b));
        }
        String expectedHash = sb.toString();

        // ----- Act -----------------------------------------------------------
        String actualHash = EncryptionUtilities.fastSHA512(tempFile);

        // ----- Assert --------------------------------------------------------
        assertNotNull("fastSHA512 should not return null for a readable file", actualHash);
        assertEquals("SHA‑512 hash does not match the expected value", expectedHash, actualHash);

        // Additional edge case: file does not exist → should return null.
        assertTrue("Temp file should exist before deletion", tempFile.exists());
        assertTrue("Failed to delete temp file", tempFile.delete());

        String nullResult = EncryptionUtilities.fastSHA512(tempFile);
        assertNull("fastSHA512 should return null for a non‑existent file", nullResult);
    }
}
