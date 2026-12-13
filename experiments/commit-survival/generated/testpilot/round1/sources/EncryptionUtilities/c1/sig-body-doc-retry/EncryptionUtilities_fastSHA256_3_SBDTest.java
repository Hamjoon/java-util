package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Tests for {@link EncryptionUtilities#fastSHA256(File)}.
 */
public class EncryptionUtilities_fastSHA256_3_SBDTest {

    @Test
    public void testFastSHA256() throws IOException, NoSuchAlgorithmException {
        // ----- 1. Prepare a temporary file with known content -----
        File tempFile = Files.createTempFile("fastSHA256Test", ".txt").toFile();
        try {
            byte[] content = "The quick brown fox jumps over the lazy dog".getBytes("UTF-8");
            Files.write(tempFile.toPath(), content);

            // ----- 2. Compute the expected SHA‑256 using JDK MessageDigest -----
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update(content);
            byte[] digest = md.digest();

            // Convert digest to upper‑case hex string (the format used by EncryptionUtilities)
            StringBuilder sb = new StringBuilder(digest.length * 2);
            for (byte b : digest) {
                sb.append(String.format("%02X", b));
            }
            String expectedHash = sb.toString();   // already upper‑case

            // ----- 3. Invoke the method under test -----
            String actualHash = EncryptionUtilities.fastSHA256(tempFile);

            // ----- 4. Verify the result -----
            assertNotNull("fastSHA256 should not return null for an existing readable file", actualHash);
            assertEquals("SHA‑256 hash does not match the expected value", expectedHash, actualHash);

            // ----- 5. Verify behaviour for a non‑existent file (still within the same test) -----
            File missing = new File(tempFile.getParentFile(), "nonexistent_" + System.nanoTime());
            assertFalse("The file should not exist", missing.exists());
            String missingHash = EncryptionUtilities.fastSHA256(missing);
            assertNull("fastSHA256 should return null when the file cannot be read", missingHash);
        } finally {
            // Clean up the temporary file
            if (tempFile != null && tempFile.exists()) {
                tempFile.delete();
            }
        }
    }
}
