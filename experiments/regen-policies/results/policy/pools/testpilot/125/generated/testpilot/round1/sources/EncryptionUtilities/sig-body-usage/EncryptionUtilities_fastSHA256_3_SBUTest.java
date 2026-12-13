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
 * Tests for {@link EncryptionUtilities#fastSHA256(File)}.
 */
public class EncryptionUtilities_fastSHA256_3_SBUTest {

    /**
     * Verifies that {@code fastSHA256(File)} returns the correct SHA‑256 hex string for an existing file
     * and returns {@code null} for a non‑existent file.
     */
    @Test
    public void testFastSHA256() throws IOException {
        // ----- arrange: create a temporary file with known content -----
        File tempFile = File.createTempFile("fastSHA256Test", ".txt");
        tempFile.deleteOnExit();

        String content = "The quick brown fox jumps over the lazy dog";
        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write(content);
        }

        // ----- act: compute the hash using the utility under test -----
        String actualHash = EncryptionUtilities.fastSHA256(tempFile);

        // ----- assert: the hash matches a manually computed SHA‑256 -----
        assertNotNull("Hash should not be null for an existing file", actualHash);
        String expectedHash = computeSHA256Hex(tempFile);
        assertEquals("SHA‑256 hash does not match expected value",
                expectedHash, actualHash.toLowerCase());

        // ----- act & assert: non‑existent file should yield null -----
        File missingFile = new File(tempFile.getParentFile(),
                "nonexistent_" + System.nanoTime() + ".txt");
        assertFalse("Test precondition: file must not exist", missingFile.exists());
        assertNull("Hash should be null for a missing file",
                EncryptionUtilities.fastSHA256(missingFile));
    }

    /**
     * Computes the SHA‑256 hash of the supplied file and returns it as a lower‑case hex string.
     *
     * @param file the file to hash
     * @return lower‑case hexadecimal representation of the SHA‑256 digest
     * @throws IOException if an I/O error occurs reading the file
     */
    private static String computeSHA256Hex(File file) throws IOException {
        MessageDigest digest;
        try {
            digest = MessageDigest.getInstance("SHA-256");
        } catch (Exception e) {
            throw new RuntimeException("SHA-256 algorithm not available", e);
        }
        byte[] bytes = Files.readAllBytes(file.toPath());
        byte[] hash = digest.digest(bytes);
        // Convert to hex string (Java 17+)
        return java.util.HexFormat.of().formatHex(hash);
    }
}
