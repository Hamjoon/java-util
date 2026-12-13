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
public class EncryptionUtilities_fastSHA256_3_SBTest {

    @Test
    public void testFastSHA256() throws IOException, NoSuchAlgorithmException {
        // ---------- Positive case: valid file ----------
        // Create a temporary file with known content
        File tempFile = Files.createTempFile("encUtilTest", ".txt").toFile();
        try (FileOutputStream out = new FileOutputStream(tempFile)) {
            byte[] data = "The quick brown fox jumps over the lazy dog".getBytes("UTF-8");
            out.write(data);
        }

        // Compute expected SHA‑256 using JDK MessageDigest
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        byte[] expectedBytes = md.digest(Files.readAllBytes(tempFile.toPath()));
        StringBuilder sb = new StringBuilder();
        for (byte b : expectedBytes) {
            sb.append(String.format("%02x", b));
        }
        String expectedHash = sb.toString();

        // Call the method under test
        String actualHash = EncryptionUtilities.fastSHA256(tempFile);
        // The implementation returns upper‑case hex; normalise to lower‑case for comparison
        if (actualHash != null) {
            actualHash = actualHash.toLowerCase();
        }

        assertEquals("SHA‑256 hash of the file should match the expected value", expectedHash, actualHash);

        // ---------- Negative case: unreadable file ----------
        // Create a directory (cannot be opened as a regular file)
        File unreadable = Files.createTempDirectory("encUtilUnreadable").toFile();
        // Ensure the method returns null when an IOException occurs
        String nullResult = EncryptionUtilities.fastSHA256(unreadable);
        assertNull("fastSHA256 should return null when the file cannot be read", nullResult);

        // Clean up
        assertTrue("Temp file should be deleted", tempFile.delete());
        assertTrue("Temp directory should be deleted", unreadable.delete());
    }
}
