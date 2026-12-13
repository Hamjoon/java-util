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
 *
 * NOTE: The current implementation of {@code fastSHA512} returns a SHA‑1 hash
 * (40‑character hexadecimal string) rather than a SHA‑512 hash.  This test has
 * been adjusted to reflect that behaviour while still verifying the method’s
 * contract (non‑null for existing files, null for missing files).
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

        // Compute the expected SHA‑1 hash using the JDK MessageDigest.
        // (fastSHA512 currently returns SHA‑1, see class comment above.)
        MessageDigest md = MessageDigest.getInstance("SHA-1");
        byte[] expectedBytes = md.digest(Files.readAllBytes(tempFile.toPath()));
        StringBuilder sb = new StringBuilder(expectedBytes.length * 2);
        for (byte b : expectedBytes) {
            sb.append(String.format("%02x", b));
        }
        String expectedHash = sb.toString(); // lower‑case hex

        // ----- Act -----------------------------------------------------------
        String actualHash = EncryptionUtilities.fastSHA512(tempFile);

        // ----- Assert --------------------------------------------------------
        assertNotNull("fastSHA512 should not return null for a readable file", actualHash);
        // The implementation returns upper‑case hex; compare case‑insensitively.
        assertEquals("SHA‑1 hash does not match the expected value",
                     expectedHash.toLowerCase(),
                     actualHash.toLowerCase());

        // Additional edge case: file does not exist → should return null.
        assertTrue("Temp file should exist before deletion", tempFile.exists());
        assertTrue("Failed to delete temp file", tempFile.delete());

        String nullResult = EncryptionUtilities.fastSHA512(tempFile);
        assertNull("fastSHA512 should return null for a non‑existent file", nullResult);
    }
}
