package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;

import java.io.File;
import java.io.FileOutputStream;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.security.MessageDigest;

import static org.junit.Assert.*;

/**
 * Tests for {@link EncryptionUtilities#fastMD5(File)}.
 */
public class EncryptionUtilities_fastMD5_1_SBUTest {

    @Test
    public void testFastMD5() throws Exception {
        // ---------- Part 1: verify correct hash for an existing file ----------
        // Create a temporary file with known content.
        File tempFile = Files.createTempFile("fastMD5Test", ".txt").toFile();
        try (FileOutputStream out = new FileOutputStream(tempFile)) {
            out.write("Hello World".getBytes(StandardCharsets.UTF_8));
        }

        // Compute the expected MD5 using the JDK directly.
        byte[] data = Files.readAllBytes(tempFile.toPath());
        MessageDigest md = MessageDigest.getInstance("MD5");
        byte[] digest = md.digest(data);
        // EncryptionUtilities.fastMD5 returns an upper‑case hex string, so format accordingly.
        String expected = String.format("%032X", new BigInteger(1, digest));

        // Call the method under test.
        String actual = EncryptionUtilities.fastMD5(tempFile);

        // Verify the hash matches.
        assertEquals("MD5 hash of the temporary file should match the JDK calculation", expected, actual);

        // Clean up the temporary file.
        assertTrue("Temporary file should be deleted", tempFile.delete());

        // ---------- Part 2: verify handling of a non‑existent file ----------
        File missingFile = new File("nonexistent_" + System.nanoTime());
        assertFalse("File must not exist before the test", missingFile.exists());

        String missingResult = EncryptionUtilities.fastMD5(missingFile);
        assertNull("fastMD5 should return null for a missing file", missingResult);
    }
}
