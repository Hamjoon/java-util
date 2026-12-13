package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.FileWriter;
import java.nio.file.Files;
import java.security.MessageDigest;

/**
 * Tests for {@link EncryptionUtilities#fastSHA512(java.io.File)}.
 */
public class EncryptionUtilities_fastSHA512_4_STest {

    @Test
    public void testFastSHA512() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Create a temporary file with deterministic content.
        File tempFile = Files.createTempFile("fastSHA512Test", ".txt").toFile();
        tempFile.deleteOnExit();

        String content = "The quick brown fox jumps over the lazy dog";
        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write(content);
        }

        // Compute the expected SHA‑512 hash using the JDK MessageDigest.
        MessageDigest md = MessageDigest.getInstance("SHA-512");
        byte[] expectedBytes = md.digest(content.getBytes("UTF-8"));
        StringBuilder sb = new StringBuilder(expectedBytes.length * 2);
        for (byte b : expectedBytes) {
            sb.append(String.format("%02x", b));
        }
        String expectedHash = sb.toString();

        // ----- Act -----------------------------------------------------------
        String actualHash = EncryptionUtilities.fastSHA512(tempFile);

        // ----- Assert --------------------------------------------------------
        assertNotNull("Hash should not be null", actualHash);
        assertEquals("SHA‑512 hash does not match expected value", expectedHash, actualHash);

        // Additional sanity check: the method should throw an exception for a
        // non‑existent file.
        File missing = new File(tempFile.getParentFile(), "nonexistent_" + System.nanoTime());
        try {
            EncryptionUtilities.fastSHA512(missing);
            fail("Expected an IllegalArgumentException for a missing file");
        } catch (IllegalArgumentException | RuntimeException e) {
            // Expected – the exact exception type depends on the implementation.
        }
    }
}
