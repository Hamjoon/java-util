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

/**
 * Tests for {@link EncryptionUtilities#fastSHA1(java.io.File)}.
 */
public class EncryptionUtilities_fastSHA1_2_SBDUTest {

    @Test
    public void testFastSHA1() throws IOException, NoSuchAlgorithmException {
        // ----- 1. Prepare a temporary file with known content -----
        File tempFile = Files.createTempFile("fastSHA1Test", ".txt").toFile();
        try (FileOutputStream out = new FileOutputStream(tempFile)) {
            // Content: "The quick brown fox jumps over the lazy dog"
            byte[] data = "The quick brown fox jumps over the lazy dog".getBytes("UTF-8");
            out.write(data);
        }

        // ----- 2. Compute the expected SHA‑1 using JDK MessageDigest -----
        MessageDigest md = MessageDigest.getInstance("SHA-1");
        byte[] expectedBytes = md.digest(Files.readAllBytes(tempFile.toPath()));
        StringBuilder sb = new StringBuilder(expectedBytes.length * 2);
        for (byte b : expectedBytes) {
            sb.append(String.format("%02x", b));
        }
        String expectedHex = sb.toString(); // lower‑case hex string

        // ----- 3. Invoke the method under test -----
        String actualHex = EncryptionUtilities.fastSHA1(tempFile);

        // ----- 4. Verify the hash matches the expected value (case‑insensitive) -----
        assertEquals(
                "SHA‑1 hash of the temporary file should match JDK calculation",
                expectedHex.toLowerCase(),
                actualHex != null ? actualHex.toLowerCase() : null
        );

        // ----- 5. Verify behavior for a non‑existent file (null result) -----
        File missing = new File(tempFile.getParentFile(),
                "nonexistent_" + System.nanoTime());
        assertFalse("File must not exist for this part of the test", missing.exists());
        assertNull("fastSHA1 should return null when the file cannot be read",
                EncryptionUtilities.fastSHA1(missing));

        // Clean up
        assertTrue("Temporary file should be deleted", tempFile.delete());
    }
}
