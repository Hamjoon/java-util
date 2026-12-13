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

/**
 * Tests for {@link EncryptionUtilities#fastSHA512(java.io.File)}.
 */
public class EncryptionUtilities_fastSHA512_4_STest {

    @Test
    public void testFastSHA512() throws IOException, NoSuchAlgorithmException {
        // Arrange: create a temporary file with known content
        File tempFile = Files.createTempFile("sha512-test", ".txt").toFile();
        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write("The quick brown fox jumps over the lazy dog");
        }

        // Compute the expected SHA‑512 hash using the JDK directly
        MessageDigest md = MessageDigest.getInstance("SHA-512");
        byte[] fileBytes = Files.readAllBytes(tempFile.toPath());
        byte[] digest = md.digest(fileBytes);
        StringBuilder sb = new StringBuilder(digest.length * 2);
        for (byte b : digest) {
            sb.append(String.format("%02x", b));
        }
        String expectedHash = sb.toString(); // lower‑case hex string

        // Act: invoke the method under test
        String actualHash = EncryptionUtilities.fastSHA512(tempFile);

        // Assert: compare hashes case‑insensitively (normalize both to lower case)
        assertEquals("SHA‑512 hash of the file does not match the expected value",
                     expectedHash, actualHash.toLowerCase());

        // Clean up
        Files.deleteIfExists(tempFile.toPath());
    }
}
