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

/**
 * Tests for {@link EncryptionUtilities#fastSHA1(File)}.
 */
public class EncryptionUtilities_fastSHA1_2_SDTest {

    @Test
    public void testFastSHA1() throws IOException, NoSuchAlgorithmException {
        // Arrange: create a temporary file with known content
        Path tempPath = Files.createTempFile("fastSHA1Test", ".txt");
        File tempFile = tempPath.toFile();
        try {
            byte[] data = "The quick brown fox jumps over the lazy dog".getBytes("UTF-8");
            Files.write(tempPath, data);

            // Compute expected SHA‑1 using the standard MessageDigest
            MessageDigest md = MessageDigest.getInstance("SHA-1");
            byte[] digest = md.digest(data);
            StringBuilder sb = new StringBuilder(digest.length * 2);
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            String expectedSha1 = sb.toString();

            // Act: invoke the method under test
            String actualSha1 = EncryptionUtilities.fastSHA1(tempFile);

            // Assert: compare case‑insensitively (EncryptionUtilities returns upper‑case hex)
            assertEquals("SHA‑1 hash of the file does not match the expected value",
                         expectedSha1.toLowerCase(),
                         actualSha1.toLowerCase());
        } finally {
            // Clean up the temporary file
            Files.deleteIfExists(tempPath);
        }
    }
}
