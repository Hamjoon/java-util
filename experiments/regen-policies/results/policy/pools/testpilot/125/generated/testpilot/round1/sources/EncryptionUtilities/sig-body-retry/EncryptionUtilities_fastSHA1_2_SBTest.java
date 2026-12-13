package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class EncryptionUtilities_fastSHA1_2_SBTest {

    @Test
    public void testFastSHA1() throws IOException, NoSuchAlgorithmException {
        // ----- Arrange: create a temporary file with known content -----
        File tempFile = Files.createTempFile("sha1test", ".txt").toFile();
        try (FileOutputStream out = new FileOutputStream(tempFile)) {
            byte[] data = "The quick brown fox jumps over the lazy dog".getBytes(StandardCharsets.UTF_8);
            out.write(data);
        }

        // ----- Compute expected SHA‑1 hash using JDK MessageDigest -----
        MessageDigest md = MessageDigest.getInstance("SHA-1");
        byte[] expectedBytes = md.digest(Files.readAllBytes(tempFile.toPath()));
        StringBuilder sb = new StringBuilder(expectedBytes.length * 2);
        for (byte b : expectedBytes) {
            sb.append(String.format("%02x", b));
        }
        String expectedHash = sb.toString(); // lower‑case hex string

        // ----- Act: invoke the method under test -----
        String actualHash = EncryptionUtilities.fastSHA1(tempFile);

        // ----- Assert: hash matches expected value (case‑insensitive) -----
        assertEquals("SHA‑1 hash of the file should match the JDK calculation",
                expectedHash.toLowerCase(),
                actualHash != null ? actualHash.toLowerCase() : null);

        // ----- Additional scenario: non‑existent file should return null -----
        File missing = new File(tempFile.getParentFile(),
                "nonexistent_" + System.nanoTime());
        assertFalse("File must not exist for this part of the test", missing.exists());
        assertNull("fastSHA1 should return null when the file does not exist",
                EncryptionUtilities.fastSHA1(missing));

        // ----- Cleanup -----
        assertTrue("Temp file should be deletable", tempFile.delete());
    }
}
