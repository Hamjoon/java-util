package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Tests for {@link EncryptionUtilities#fastSHA256(File)}.
 */
public class EncryptionUtilities_fastSHA256_3_SUTest {

    @Test
    public void testFastSHA256() throws IOException, NoSuchAlgorithmException {
        // Arrange: create a temporary file with known content
        File tempFile = File.createTempFile("sha256-test", ".txt");
        tempFile.deleteOnExit();
        String content = "The quick brown fox jumps over the lazy dog";
        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write(content);
        }

        // Compute the expected SHA‑256 hash using the JDK MessageDigest
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        byte[] digest = md.digest(content.getBytes("UTF-8"));
        StringBuilder sb = new StringBuilder(digest.length * 2);
        for (byte b : digest) {
            sb.append(String.format("%02x", b));
        }
        String expectedHash = sb.toString();

        // Act: invoke the method under test
        String actualHash = EncryptionUtilities.fastSHA256(tempFile);

        // Assert: the hashes must match (case‑insensitive)
        assertEquals("SHA‑256 hash mismatch", expectedHash.toLowerCase(), actualHash.toLowerCase());
    }
}
