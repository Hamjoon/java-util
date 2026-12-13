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
 * Tests for {@link EncryptionUtilities#fastMD5(File)}.
 */
public class EncryptionUtilities_fastMD5_1_SBTest {

    @Test
    public void testFastMD5() throws IOException, NoSuchAlgorithmException {
        // ---------- Positive case: file exists ----------
        // Create a temporary file with known content
        File tempFile = Files.createTempFile("fastMD5Test", ".txt").toFile();
        try (FileOutputStream out = new FileOutputStream(tempFile)) {
            byte[] data = "The quick brown fox jumps over the lazy dog".getBytes("UTF-8");
            out.write(data);
        }

        // Compute expected MD5 using the JDK directly
        MessageDigest md = MessageDigest.getInstance("MD5");
        byte[] expectedBytes = md.digest(Files.readAllBytes(tempFile.toPath()));
        // EncryptionUtilities.fastMD5 returns an upper‑case hex string, so normalise expected value
        String expectedHex = toHex(expectedBytes).toUpperCase();

        // Call the method under test
        String actualHex = EncryptionUtilities.fastMD5(tempFile);

        // Verify the hash matches (case‑insensitive comparison)
        assertEquals("MD5 hash should match the expected value", expectedHex, actualHex);

        // ---------- Negative case: file cannot be read ----------
        // Delete the file so that it no longer exists
        assertTrue("Temp file should be deleted", tempFile.delete());

        // The method is specified to return null on IOException
        String resultWhenMissing = EncryptionUtilities.fastMD5(tempFile);
        assertNull("fastMD5 should return null when the file cannot be opened", resultWhenMissing);
    }

    /** Helper to convert a byte array to a lower‑case hex string. */
    private static String toHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(Character.forDigit((b >> 4) & 0xF, 16));
            sb.append(Character.forDigit(b & 0xF, 16));
        }
        return sb.toString();
    }
}
