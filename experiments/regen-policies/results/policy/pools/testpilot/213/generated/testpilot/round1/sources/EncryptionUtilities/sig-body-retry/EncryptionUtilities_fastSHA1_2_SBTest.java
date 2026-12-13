package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class EncryptionUtilities_fastSHA1_2_SBTest {

    @Test
    public void testFastSHA1() throws IOException, NoSuchAlgorithmException {
        // ----- Part 1: verify correct hash for an existing file -----
        // Create a temporary file with known content
        File tempFile = Files.createTempFile("sha1test", ".txt").toFile();
        try {
            byte[] data = "The quick brown fox jumps over the lazy dog".getBytes("UTF-8");
            Files.write(tempFile.toPath(), data);

            // Compute expected SHA‑1 using standard MessageDigest
            MessageDigest md = MessageDigest.getInstance("SHA-1");
            byte[] expectedBytes = md.digest(data);
            String expectedHex = toHex(expectedBytes);

            // Call the method under test
            String actualHex = EncryptionUtilities.fastSHA1(tempFile);
            // EncryptionUtilities.fastSHA1 returns upper‑case hex; normalise to lower‑case for comparison
            actualHex = actualHex != null ? actualHex.toLowerCase() : null;

            // Assert that the hashes match
            assertEquals("SHA‑1 hash of the temporary file should match the expected value",
                         expectedHex, actualHex);
        } finally {
            // Clean up the temporary file
            tempFile.delete();
        }

        // ----- Part 2: verify null is returned for a non‑existent file -----
        File missing = new File("this_file_should_not_exist_12345.tmp");
        // Ensure the file truly does not exist
        assertFalse("Pre‑condition: missing file must not exist", missing.exists());

        String resultForMissing = EncryptionUtilities.fastSHA1(missing);
        assertNull("fastSHA1 should return null when the file does not exist", resultForMissing);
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
