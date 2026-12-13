package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Tests for {@link EncryptionUtilities#fastSHA1(java.io.File)}.
 */
public class EncryptionUtilities_fastSHA1_2_SBTest {

    @Test
    public void testFastSHA1() throws IOException, NoSuchAlgorithmException {
        // ----- Positive case: file exists and hash is computed correctly -----
        // Create a temporary file with known content.
        File tempFile = File.createTempFile("fastSHA1Test", ".txt");
        tempFile.deleteOnExit();
        String content = "The quick brown fox jumps over the lazy dog";
        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write(content);
        }

        // Compute expected SHA‑1 using the JDK MessageDigest.
        MessageDigest md = MessageDigest.getInstance("SHA-1");
        byte[] expectedBytes = md.digest(content.getBytes(StandardCharsets.UTF_8));
        StringBuilder sb = new StringBuilder(expectedBytes.length * 2);
        for (byte b : expectedBytes) {
            sb.append(String.format("%02x", b));
        }
        String expectedHash = sb.toString();

        // Call the method under test.
        String actualHash = EncryptionUtilities.fastSHA1(tempFile);

        // Verify the hash matches (case‑insensitive, because fastSHA1 may return upper‑case hex).
        assertEquals("SHA‑1 hash of the file should match the JDK calculation",
                expectedHash.toLowerCase(),
                actualHash != null ? actualHash.toLowerCase() : null);

        // ----- Negative case: file does not exist, method should return null -----
        File nonExistent = new File(tempFile.getParentFile(), "definitely_not_here_12345.tmp");
        assertFalse("Make sure the file truly does not exist", nonExistent.exists());

        String nullResult = EncryptionUtilities.fastSHA1(nonExistent);
        assertNull("fastSHA1 should return null when an IOException occurs (e.g., file not found)", nullResult);
    }
}
