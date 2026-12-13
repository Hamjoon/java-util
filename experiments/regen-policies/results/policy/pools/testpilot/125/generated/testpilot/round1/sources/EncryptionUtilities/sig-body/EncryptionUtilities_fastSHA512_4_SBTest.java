package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class EncryptionUtilities_fastSHA512_4_SBTest {

    @Test
    public void testFastSHA512() throws IOException, NoSuchAlgorithmException {
        // ----- Part 1: verify correct hash for an existing file -----
        // Create a temporary file with known content
        File tempFile = Files.createTempFile("encUtilTest", ".txt").toFile();
        try {
            byte[] content = "The quick brown fox jumps over the lazy dog".getBytes("UTF-8");
            Files.write(tempFile.toPath(), content);

            // Compute expected SHA‑512 hash using JDK MessageDigest
            MessageDigest md = MessageDigest.getInstance("SHA-512");
            byte[] expectedDigest = md.digest(content);
            String expectedHex = bytesToHex(expectedDigest);

            // Call the method under test
            String actualHex = EncryptionUtilities.fastSHA512(tempFile);

            // Assert that the hashes match
            assertEquals("SHA‑512 hash should match the JDK calculation", expectedHex, actualHex);
        } finally {
            // Clean up the temporary file
            tempFile.delete();
        }

        // ----- Part 2: verify null is returned for a non‑existent file -----
        File missingFile = new File("nonexistent_" + System.nanoTime());
        assertFalse("File should not exist before test", missingFile.exists());

        String resultForMissing = EncryptionUtilities.fastSHA512(missingFile);
        assertNull("fastSHA512 should return null for a missing file", resultForMissing);
    }

    // Helper to convert a byte array to a lower‑case hex string
    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(Character.forDigit((b >> 4) & 0xF, 16));
            sb.append(Character.forDigit(b & 0xF, 16));
        }
        return sb.toString();
    }
}
