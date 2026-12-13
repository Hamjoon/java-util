package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class EncryptionUtilities_fastSHA1_2_SBDTest {

    @Test
    public void testFastSHA1() throws IOException, NoSuchAlgorithmException {
        // ----- Part 1: verify correct SHA‑1 for a real file -----
        // Create a temporary file with known content
        File tempFile = Files.createTempFile("sha1test", ".txt").toFile();
        try {
            byte[] content = "The quick brown fox jumps over the lazy dog".getBytes("UTF-8");
            try (FileOutputStream out = new FileOutputStream(tempFile)) {
                out.write(content);
            }

            // Compute expected SHA‑1 using standard MessageDigest
            MessageDigest md = MessageDigest.getInstance("SHA-1");
            md.update(content);
            String expected = toHex(md.digest());

            // Call the method under test
            String actual = EncryptionUtilities.fastSHA1(tempFile);
            // EncryptionUtilities.fastSHA1 returns upper‑case hex; normalise to lower‑case for comparison
            if (actual != null) {
                actual = actual.toLowerCase();
            }

            // Verify the result matches the expected hash
            assertEquals("SHA‑1 hash should match the standard MessageDigest result", expected, actual);
        } finally {
            // Clean up the temporary file
            tempFile.delete();
        }

        // ----- Part 2: verify handling of a non‑existent file -----
        File missingFile = new File("this_file_does_not_exist_12345.tmp");
        // Ensure the file truly does not exist
        if (missingFile.exists()) {
            missingFile.delete();
        }

        String resultForMissing = EncryptionUtilities.fastSHA1(missingFile);
        assertNull("fastSHA1 should return null when the file cannot be opened", resultForMissing);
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
