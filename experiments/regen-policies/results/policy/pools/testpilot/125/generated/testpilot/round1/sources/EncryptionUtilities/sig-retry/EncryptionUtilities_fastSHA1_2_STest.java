package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.util.Formatter;

public class EncryptionUtilities_fastSHA1_2_STest {

    @Test
    public void testFastSHA1() throws Exception {
        // Arrange: create a temporary file with known content
        File tempFile = Files.createTempFile("sha1_test_", ".txt").toFile();
        try {
            byte[] content = "The quick brown fox jumps over the lazy dog".getBytes("UTF-8");
            Files.write(tempFile.toPath(), content);

            // Compute the expected SHA‑1 hash using the JDK
            MessageDigest md = MessageDigest.getInstance("SHA-1");
            byte[] expectedBytes = md.digest(content);
            // fastSHA1 returns an upper‑case hex string, so normalise the expected value accordingly
            String expectedHash = toHex(expectedBytes).toUpperCase();

            // Act: invoke the method under test
            String actualHash = EncryptionUtilities.fastSHA1(tempFile);

            // Assert: verify the hash matches the expected value (case‑insensitive comparison)
            assertNotNull("fastSHA1 should not return null for an existing file", actualHash);
            assertEquals("SHA‑1 hash produced by fastSHA1 does not match the expected value",
                         expectedHash, actualHash);
        } finally {
            // Clean up the temporary file
            tempFile.delete();
        }
    }

    // Helper to convert a byte array to a lower‑case hex string
    private static String toHex(byte[] bytes) {
        Formatter formatter = new Formatter();
        for (byte b : bytes) {
            formatter.format("%02x", b);
        }
        String hex = formatter.toString();
        formatter.close();
        return hex;
    }
}
