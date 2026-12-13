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

public class EncryptionUtilities_fastSHA1_2_SBUTest {

    @Test
    public void testFastSHA1() throws IOException, NoSuchAlgorithmException {
        // ----- Part 1: verify correct SHA‑1 for a real file -----
        // Create a temporary file with known content
        File tempFile = Files.createTempFile("sha1test", ".txt").toFile();
        tempFile.deleteOnExit();
        byte[] data = "The quick brown fox jumps over the lazy dog".getBytes("UTF-8");
        try (FileOutputStream out = new FileOutputStream(tempFile)) {
            out.write(data);
        }

        // Compute expected SHA‑1 using the JDK MessageDigest
        MessageDigest md = MessageDigest.getInstance("SHA-1");
        byte[] expectedBytes = md.digest(data);
        String expectedHex = toHex(expectedBytes);

        // Call the method under test
        String actualHex = EncryptionUtilities.fastSHA1(tempFile);

        // Verify the hash matches (case‑insensitive comparison)
        assertEquals("SHA‑1 hash should match the JDK calculation",
                expectedHex.toLowerCase(),
                actualHex != null ? actualHex.toLowerCase() : null);

        // ----- Part 2: verify behaviour for a non‑existent file -----
        File missing = new File(tempFile.getParentFile(),
                "does-not-exist-" + System.nanoTime());
        assertFalse("File must not exist for this part of the test", missing.exists());

        String missingResult = EncryptionUtilities.fastSHA1(missing);
        assertNull("fastSHA1 should return null when the file does not exist", missingResult);
    }

    // Helper to convert a byte array to a lower‑case hex string
    private static String toHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(Character.forDigit((b >> 4) & 0xF, 16));
            sb.append(Character.forDigit(b & 0xF, 16));
        }
        return sb.toString();
    }
}
