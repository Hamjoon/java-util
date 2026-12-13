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
 * Tests for {@link EncryptionUtilities#fastSHA256(File)}.
 */
public class EncryptionUtilities_fastSHA256_3_SBDUTest {

    @Test
    public void testFastSHA256() throws IOException, NoSuchAlgorithmException {
        // ---------- 1. Verify correct hash for a known file ----------
        // Create a temporary file with deterministic content
        File tempFile = Files.createTempFile("fastSHA256Test", ".txt").toFile();
        try (FileOutputStream out = new FileOutputStream(tempFile)) {
            byte[] data = "The quick brown fox jumps over the lazy dog".getBytes("UTF-8");
            out.write(data);
        }

        // Compute the expected SHA‑256 using the JDK MessageDigest
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        byte[] expectedBytes = md.digest(Files.readAllBytes(tempFile.toPath()));
        StringBuilder sb = new StringBuilder(expectedBytes.length * 2);
        for (byte b : expectedBytes) {
            sb.append(String.format("%02x", b));
        }
        String expectedHash = sb.toString(); // lower‑case hex string

        // Call the method under test
        String actualHash = EncryptionUtilities.fastSHA256(tempFile);
        // EncryptionUtilities returns upper‑case hex; normalise to lower‑case for comparison
        if (actualHash != null) {
            actualHash = actualHash.toLowerCase();
        }

        // Assert that the hashes match
        assertEquals("SHA‑256 hash should match the JDK calculation", expectedHash, actualHash);

        // ---------- 2. Verify handling of a non‑existent file ----------
        File missing = new File(tempFile.getParentFile(),
                "does_not_exist_" + System.nanoTime() + ".dat");
        assertFalse("File must not exist for this part of the test", missing.exists());

        String missingHash = EncryptionUtilities.fastSHA256(missing);
        assertNull("fastSHA256 should return null for a missing file", missingHash);

        // Clean up
        assertTrue("Temporary file should be deleted", tempFile.delete());
    }
}
