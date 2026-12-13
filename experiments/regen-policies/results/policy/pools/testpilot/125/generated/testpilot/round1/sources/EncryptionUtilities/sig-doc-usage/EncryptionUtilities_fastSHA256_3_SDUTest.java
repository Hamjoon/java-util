package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Tests for {@link EncryptionUtilities#fastSHA256(java.io.File)}.
 */
public class EncryptionUtilities_fastSHA256_3_SDUTest {

    @Test
    public void testFastSHA256() throws IOException, NoSuchAlgorithmException {
        // ----- Part 1: Verify correct hash for a known file -----
        // Create a temporary file with deterministic content
        File tempFile = File.createTempFile("fastSHA256Test", ".txt");
        tempFile.deleteOnExit();

        byte[] content = "The quick brown fox jumps over the lazy dog".getBytes("UTF-8");
        try (FileOutputStream out = new FileOutputStream(tempFile)) {
            out.write(content);
        }

        // Compute expected SHA‑256 using JDK MessageDigest
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        byte[] expectedBytes = md.digest(content);
        String expectedHex = bytesToHex(expectedBytes);

        // Call the method under test
        String actualHex = EncryptionUtilities.fastSHA256(tempFile);

        // Assert that the hash matches the expected value
        assertEquals("SHA‑256 hash should match the JDK implementation", expectedHex, actualHex);

        // ----- Part 2: Verify null is returned for an unreadable / non‑existent file -----
        File missingFile = new File(tempFile.getParentFile(), "nonexistent_" + System.nanoTime());
        // Ensure the file truly does not exist
        assertFalse("File must not exist before test", missingFile.exists());

        String resultForMissing = EncryptionUtilities.fastSHA256(missingFile);
        assertThat("Method should return null for a file that cannot be read", resultForMissing, Matchers.nullValue());
    }

    // Helper to convert a byte array to a lower‑case hexadecimal string
    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(Character.forDigit((b >> 4) & 0xF, 16));
            sb.append(Character.forDigit(b & 0xF, 16));
        }
        return sb.toString();
    }
}
