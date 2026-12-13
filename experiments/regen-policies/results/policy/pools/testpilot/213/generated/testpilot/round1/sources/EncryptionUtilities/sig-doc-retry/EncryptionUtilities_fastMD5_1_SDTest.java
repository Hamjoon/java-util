package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Tests for {@link EncryptionUtilities#fastMD5(File)}.
 */
public class EncryptionUtilities_fastMD5_1_SDTest {

    @Test
    public void testFastMD5() throws IOException, NoSuchAlgorithmException {
        // ----- 1. Prepare a temporary file with known content -----
        File tempFile = File.createTempFile("fastMD5Test", ".txt");
        tempFile.deleteOnExit();
        byte[] data = "The quick brown fox jumps over the lazy dog".getBytes("UTF-8");
        try (FileOutputStream out = new FileOutputStream(tempFile)) {
            out.write(data);
        }

        // ----- 2. Compute the expected MD5 using the JDK MessageDigest -----
        MessageDigest md = MessageDigest.getInstance("MD5");
        byte[] digest = md.digest(data);
        String expectedHex = bytesToHex(digest); // lower‑case hex

        // ----- 3. Call the method under test -----
        String actualHex = EncryptionUtilities.fastMD5(tempFile);
        // EncryptionUtilities.fastMD5 returns upper‑case hex; normalise to lower‑case for comparison
        if (actualHex != null) {
            actualHex = actualHex.toLowerCase();
        }

        // ----- 4. Verify the result matches the expected value -----
        assertNotNull("fastMD5 should not return null for a readable file", actualHex);
        assertEquals("MD5 hash does not match the expected value", expectedHex, actualHex);

        // ----- 5. Verify behaviour for a non‑existent file (should return null) -----
        File missing = new File(tempFile.getParentFile(), "nonexistent_" + System.nanoTime());
        assertFalse("The test file must not exist", missing.exists());
        assertNull("fastMD5 should return null when the file cannot be read", EncryptionUtilities.fastMD5(missing));
    }

    // Helper to convert a byte array to a lower‑case hex string (matches EncryptionUtilities output)
    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(Character.forDigit((b >> 4) & 0xF, 16));
            sb.append(Character.forDigit(b & 0xF, 16));
        }
        return sb.toString();
    }
}
