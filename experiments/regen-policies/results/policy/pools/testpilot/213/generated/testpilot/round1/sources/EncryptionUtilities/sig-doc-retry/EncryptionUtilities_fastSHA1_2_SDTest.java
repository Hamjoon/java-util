package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link EncryptionUtilities#fastSHA1(java.io.File)}.
 */
public class EncryptionUtilities_fastSHA1_2_SDTest {

    @Test
    public void testFastSHA1() throws IOException, NoSuchAlgorithmException {
        // ----- Prepare a temporary file with known content -----
        File tempFile = File.createTempFile("fastSHA1Test", ".txt");
        tempFile.deleteOnExit();
        byte[] data = "The quick brown fox jumps over the lazy dog".getBytes(StandardCharsets.UTF_8);
        try (FileOutputStream fos = new FileOutputStream(tempFile)) {
            fos.write(data);
        }

        // ----- Compute the expected SHA‑1 hash using JDK MessageDigest -----
        MessageDigest md = MessageDigest.getInstance("SHA-1");
        byte[] digest = md.digest(data);
        StringBuilder sb = new StringBuilder(digest.length * 2);
        for (byte b : digest) {
            // EncryptionUtilities.fastSHA1 returns upper‑case hex, so we format the expected value the same way
            sb.append(String.format("%02X", b));
        }
        String expectedHash = sb.toString();

        // ----- Invoke the method under test -----
        String actualHash = EncryptionUtilities.fastSHA1(tempFile);
        assertNotNull("fastSHA1 should not return null for a readable file", actualHash);
        assertEquals("SHA‑1 hash does not match expected value", expectedHash, actualHash);

        // ----- Verify behavior for a non‑existent file (should return null) -----
        File missing = new File(tempFile.getParentFile(),
                "nonexistent_" + System.nanoTime());
        assertFalse("Test setup error: file should not exist", missing.exists());
        assertNull("fastSHA1 should return null when the file cannot be read",
                EncryptionUtilities.fastSHA1(missing));
    }
}
