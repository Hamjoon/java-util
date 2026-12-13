package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class EncryptionUtilities_fastSHA1_2_SBUTest {

    @Test
    public void testFastSHA1() throws IOException, NoSuchAlgorithmException {
        // ----- Part 1: Verify correct SHA‑1 hash for a real file -----
        // Create a temporary file with known content
        Path tempPath = Files.createTempFile("sha1test", ".txt");
        File tempFile = tempPath.toFile();
        byte[] content = "The quick brown fox jumps over the lazy dog".getBytes("UTF-8");
        Files.write(tempPath, content);

        // Compute expected SHA‑1 using standard MessageDigest
        MessageDigest md = MessageDigest.getInstance("SHA-1");
        byte[] expectedBytes = md.digest(content);
        String expectedHash = bytesToHex(expectedBytes).toLowerCase();

        // Call the method under test
        String actualHash = EncryptionUtilities.fastSHA1(tempFile);
        // Normalize case to match the expected lower‑case representation
        if (actualHash != null) {
            actualHash = actualHash.toLowerCase();
        }

        // Assert that the hashes match
        assertEquals("SHA‑1 hash should match the expected value", expectedHash, actualHash);

        // Clean up the temporary file
        Files.deleteIfExists(tempPath);

        // ----- Part 2: Verify handling of a non‑existent file -----
        File missingFile = new File(tempFile.getParentFile(), "does_not_exist_12345.tmp");
        assertFalse("File should not exist before test", missingFile.exists());

        String missingResult = EncryptionUtilities.fastSHA1(missingFile);
        assertNull("fastSHA1 should return null for a missing file", missingResult);
    }

    // Helper to convert a byte array to a hex string
    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(Character.forDigit((b >> 4) & 0xF, 16));
            sb.append(Character.forDigit(b & 0xF, 16));
        }
        return sb.toString();
    }
}
