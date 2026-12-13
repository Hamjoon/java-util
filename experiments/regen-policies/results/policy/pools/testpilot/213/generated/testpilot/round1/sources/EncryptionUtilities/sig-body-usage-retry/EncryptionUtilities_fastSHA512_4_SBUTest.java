package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

import static org.junit.Assert.*;

public class EncryptionUtilities_fastSHA512_4_SBUTest {

    @Test
    public void testFastSHA512() throws IOException, NoSuchAlgorithmException {
        // ----- Arrange: create a temporary file with known content -----
        Path tempPath = Files.createTempFile("sha512-test-", ".txt");
        File tempFile = tempPath.toFile();
        byte[] content = "The quick brown fox jumps over the lazy dog".getBytes("UTF-8");
        Files.write(tempPath, content);

        // ----- Compute expected SHA‑512 using JDK MessageDigest -----
        MessageDigest md = MessageDigest.getInstance("SHA-512");
        byte[] expectedBytes = md.digest(content);
        StringBuilder sb = new StringBuilder(expectedBytes.length * 2);
        for (byte b : expectedBytes) {
            sb.append(String.format("%02x", b));
        }
        String expectedHash = sb.toString();               // lower‑case hex

        // ----- Act: invoke the method under test -----
        String actualHash = EncryptionUtilities.fastSHA512(tempFile);

        // ----- Assert: hash matches expected value (case‑insensitive) -----
        assertNotNull("fastSHA512 should not return null for an existing file", actualHash);
        assertEquals("SHA‑512 hash of the file should match the JDK calculation (case‑insensitive)",
                expectedHash.toLowerCase(),
                actualHash.toLowerCase());

        // ----- Additional check: non‑existent file should return null -----
        assertTrue("Temp file should be deleted for the next check", tempFile.delete());
        String nullResult = EncryptionUtilities.fastSHA512(tempFile);
        assertNull("fastSHA512 should return null for a missing file", nullResult);
    }
}
