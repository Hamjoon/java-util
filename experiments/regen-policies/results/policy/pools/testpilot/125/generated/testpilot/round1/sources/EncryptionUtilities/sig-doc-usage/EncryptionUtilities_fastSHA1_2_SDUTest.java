package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Tests for {@link EncryptionUtilities#fastSHA1(java.io.File)}.
 */
public class EncryptionUtilities_fastSHA1_2_SDUTest {

    @Test
    public void testFastSHA1() throws IOException, NoSuchAlgorithmException {
        // ---------- part 1: verify correct hash for a known file ----------
        // Create a temporary file with deterministic content
        File tempFile = File.createTempFile("fastSHA1Test", ".txt");
        tempFile.deleteOnExit();
        byte[] content = "The quick brown fox jumps over the lazy dog".getBytes("UTF-8");
        try (FileOutputStream fos = new FileOutputStream(tempFile)) {
            fos.write(content);
        }

        // Compute expected SHA‑1 using the JDK MessageDigest
        MessageDigest md = MessageDigest.getInstance("SHA-1");
        byte[] expectedBytes = md.digest(content);
        String expectedHex = bytesToHex(expectedBytes).toLowerCase();

        // Call the method under test
        String actualHex = EncryptionUtilities.fastSHA1(tempFile);
        assertNotNull("fastSHA1 should not return null for a readable file", actualHex);
        assertEquals("SHA‑1 hash does not match expected value", expectedHex, actualHex.toLowerCase());

        // ---------- part 2: verify null is returned for an unreadable / non‑existent file ----------
        File missingFile = new File(tempFile.getParentFile(),
                "nonexistent_" + System.nanoTime() + ".dat");
        // Ensure the file truly does not exist
        assertFalse("Test setup error: file should not exist", missingFile.exists());

        String resultForMissing = EncryptionUtilities.fastSHA1(missingFile);
        assertNull("fastSHA1 should return null when the file cannot be read", resultForMissing);
    }

    // Helper to convert a byte array to a hex string
    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            // mask with 0xff to treat as unsigned
            sb.append(Character.forDigit((b >> 4) & 0xF, 16));
            sb.append(Character.forDigit(b & 0xF, 16));
        }
        return sb.toString();
    }
}
