package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link EncryptionUtilities#fastSHA512(File)}.
 */
public class EncryptionUtilities_fastSHA512_4_STest {

    @Test
    public void testFastSHA512() throws IOException, NoSuchAlgorithmException {
        // Arrange: create a temporary file with known content
        File tempFile = Files.createTempFile("fastSHA512Test", ".txt").toFile();
        try {
            String content = "The quick brown fox jumps over the lazy dog";
            try (FileWriter writer = new FileWriter(tempFile)) {
                writer.write(content);
            }

            // Compute the expected SHA‑512 hash using the JDK directly
            MessageDigest md = MessageDigest.getInstance("SHA-512");
            byte[] digest = md.digest(content.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(digest.length * 2);
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            // Normalize to lower‑case for a case‑insensitive comparison
            String expectedHash = sb.toString().toLowerCase();

            // Act: invoke the method under test
            String actualHash = EncryptionUtilities.fastSHA512(tempFile);

            // Normalize the actual hash to lower‑case as well
            String actualHashNormalized = actualHash.toLowerCase();

            // Assert: the hashes must match (case‑insensitive)
            assertEquals("SHA‑512 hash of the file does not match the expected value",
                         expectedHash, actualHashNormalized);
        } finally {
            // Clean up the temporary file
            if (tempFile.exists()) {
                tempFile.delete();
            }
        }
    }
}
