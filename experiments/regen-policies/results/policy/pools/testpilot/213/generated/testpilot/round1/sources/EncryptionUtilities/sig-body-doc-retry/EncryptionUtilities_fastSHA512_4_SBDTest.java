package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Tests for {@link EncryptionUtilities#fastSHA512(java.io.File)}.
 */
public class EncryptionUtilities_fastSHA512_4_SBDTest {

    @Test
    public void testFastSHA512() throws IOException, NoSuchAlgorithmException {
        // ----- Part 1: verify correct hash for an existing file -----
        // Create a temporary file with known content
        File tempFile = File.createTempFile("fastSHA512Test", ".txt");
        try {
            byte[] content = "The quick brown fox jumps over the lazy dog".getBytes("UTF-8");
            Files.write(tempFile.toPath(), content);

            // Compute expected SHA‑512 using the JDK MessageDigest
            MessageDigest md = MessageDigest.getInstance("SHA-512");
            byte[] digest = md.digest(content);
            String expectedHex = toHex(digest);

            // Call the method under test
            String actualHex = EncryptionUtilities.fastSHA512(tempFile);
            // Normalize case to avoid mismatches due to upper‑case vs lower‑case output
            if (actualHex != null) {
                actualHex = actualHex.toLowerCase();
            }

            // Verify the hash matches
            assertEquals("SHA‑512 hash of the file should match the JDK calculation",
                         expectedHex, actualHex);
        } finally {
            // Ensure the temporary file is removed
            tempFile.delete();
        }

        // ----- Part 2: verify null is returned for a non‑existent file -----
        File missingFile = new File("this_file_should_not_exist_1234567890.tmp");
        // Guard against the unlikely case that the file actually exists
        if (missingFile.exists()) {
            missingFile.delete();
        }
        assertNull("fastSHA512 should return null when the file cannot be read",
                EncryptionUtilities.fastSHA512(missingFile));
    }

    /** Helper to convert a byte array to a lower‑case hexadecimal string. */
    private static String toHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(Character.forDigit((b >> 4) & 0xF, 16));
            sb.append(Character.forDigit(b & 0xF, 16));
        }
        return sb.toString();
    }
}
