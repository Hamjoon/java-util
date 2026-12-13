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
 * Tests for {@link EncryptionUtilities#fastSHA1(java.io.File)}.
 */
public class EncryptionUtilities_fastSHA1_2_SDUTest {

    @Test
    public void testFastSHA1() throws IOException, NoSuchAlgorithmException {
        // ----- part 1: verify correct hash for a known file -----
        String content = "The quick brown fox jumps over the lazy dog";
        File tempFile = File.createTempFile("fastSHA1Test", ".txt");
        tempFile.deleteOnExit();

        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write(content);
        }

        // Compute expected SHA‑1 using the JDK MessageDigest
        MessageDigest md = MessageDigest.getInstance("SHA-1");
        byte[] expectedBytes = md.digest(content.getBytes("UTF-8"));
        // fastSHA1 returns an upper‑case hex string, so we normalise the expected value
        String expectedHex = bytesToHex(expectedBytes).toUpperCase();

        // Call the method under test
        String actualHex = EncryptionUtilities.fastSHA1(tempFile);

        assertNotNull("fastSHA1 should not return null for a readable file", actualHex);
        assertEquals("SHA‑1 hash does not match expected value", expectedHex, actualHex);

        // ----- part 2: verify null is returned for an unreadable / non‑existent file -----
        File missing = new File(tempFile.getParentFile(),
                "nonexistent_" + System.nanoTime() + ".txt");
        assertFalse("Test file must not exist", missing.exists());

        String missingResult = EncryptionUtilities.fastSHA1(missing);
        assertNull("fastSHA1 should return null when the file cannot be read", missingResult);
    }

    // -----------------------------------------------------------------------
    // Helper to convert a byte array to a lower‑case hexadecimal string.
    // -----------------------------------------------------------------------
    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(Character.forDigit((b >> 4) & 0xF, 16));
            sb.append(Character.forDigit(b & 0xF, 16));
        }
        return sb.toString();
    }
}
