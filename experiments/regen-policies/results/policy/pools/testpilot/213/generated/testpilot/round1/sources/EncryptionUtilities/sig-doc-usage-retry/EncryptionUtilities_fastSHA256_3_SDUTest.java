package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.FileWriter;
import java.security.MessageDigest;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link EncryptionUtilities#fastSHA256(File)}.
 */
public class EncryptionUtilities_fastSHA256_3_SDUTest {

    @Test
    public void testFastSHA256() throws Exception {
        // ----- 1. Verify correct hash for a known file -----
        // Create a temporary file with deterministic content.
        File tempFile = File.createTempFile("fastSHA256Test", ".txt");
        tempFile.deleteOnExit();
        String content = "The quick brown fox jumps over the lazy dog";
        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write(content);
        }

        // Compute the expected SHA‑256 using the JDK MessageDigest.
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        byte[] expectedBytes = md.digest(content.getBytes(StandardCharsets.UTF_8));
        // Ensure the expected hash is lower‑case to match the method's contract.
        String expectedHash = String.format("%064x", new BigInteger(1, expectedBytes)).toLowerCase();

        // Call the method under test.
        String actualHash = EncryptionUtilities.fastSHA256(tempFile);

        // The method should return the same hexadecimal string (lower‑case).
        assertEquals("SHA‑256 hash does not match expected value", expectedHash, actualHash);

        // ----- 2. Verify handling of a non‑existent file -----
        File missingFile = new File("nonexistent_" + System.nanoTime() + ".tmp");
        assertFalse("Test file should not exist", missingFile.exists());

        String missingResult = EncryptionUtilities.fastSHA256(missingFile);
        assertNull("fastSHA256 should return null for a file that cannot be read", missingResult);
    }
}
