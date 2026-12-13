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
 * Tests for {@link EncryptionUtilities#fastSHA512(File)}.
 */
public class EncryptionUtilities_fastSHA512_4_SDTest {

    @Test
    public void testFastSHA512() throws IOException, NoSuchAlgorithmException {
        // ----- Arrange -------------------------------------------------------
        // Create a temporary file with deterministic content.
        File tempFile = Files.createTempFile("fastSHA512Test", ".txt").toFile();
        try {
            byte[] content = "The quick brown fox jumps over the lazy dog".getBytes("UTF-8");
            Files.write(tempFile.toPath(), content);

            // Compute the expected SHA‑512 hash using the JDK MessageDigest.
            MessageDigest md = MessageDigest.getInstance("SHA-512");
            byte[] digest = md.digest(content);
            StringBuilder sb = new StringBuilder(digest.length * 2);
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            String expectedHash = sb.toString();

            // ----- Act ---------------------------------------------------------
            String actualHash = EncryptionUtilities.fastSHA512(tempFile);
            String nullHash   = EncryptionUtilities.fastSHA512(new File("non‑existent‑file-12345.tmp"));

            // ----- Assert ------------------------------------------------------
            assertEquals("SHA‑512 hash should match the JDK reference implementation", expectedHash, actualHash);
            assertNull("fastSHA512 should return null for a file that cannot be read", nullHash);
        } finally {
            // Clean up the temporary file regardless of test outcome.
            tempFile.delete();
        }
    }
}
