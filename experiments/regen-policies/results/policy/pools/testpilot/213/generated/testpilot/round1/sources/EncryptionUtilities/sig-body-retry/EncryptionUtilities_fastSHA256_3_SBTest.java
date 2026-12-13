package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class EncryptionUtilities_fastSHA256_3_SBTest {

    @Test
    public void testFastSHA256() throws IOException, NoSuchAlgorithmException {
        // ----- Part 1: verify correct hash for an existing file -----
        // Create a temporary file with known content
        File tempFile = File.createTempFile("sha256test", ".txt");
        tempFile.deleteOnExit();
        byte[] content = "The quick brown fox jumps over the lazy dog".getBytes("UTF-8");
        try (FileOutputStream out = new FileOutputStream(tempFile)) {
            out.write(content);
        }

        // Compute expected SHA‑256 using JDK MessageDigest
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        byte[] expectedBytes = md.digest(content);
        String expectedHash = toHex(expectedBytes);

        // Call the method under test
        String actualHash = EncryptionUtilities.fastSHA256(tempFile);

        // The implementation returns an upper‑case hex string; normalise to lower‑case for comparison
        assertEquals("SHA‑256 hash should match the expected value",
                     expectedHash,
                     actualHash != null ? actualHash.toLowerCase() : null);

        // ----- Part 2: verify null is returned for a non‑existent file -----
        File missingFile = new File(tempFile.getParentFile(), "definitely_not_here_12345.tmp");
        assertFalse("File must not exist for this part of the test", missingFile.exists());

        String missingResult = EncryptionUtilities.fastSHA256(missingFile);
        assertNull("fastSHA256 should return null when the file does not exist", missingResult);
    }

    // Helper to convert a byte array to a lower‑case hex string
    private static String toHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(Character.forDigit((b >> 4) & 0xF, 16));
            sb.append(Character.forDigit(b & 0xF, 16));
        }
        return sb.toString();
    }
}
