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
 * Tests for {@link EncryptionUtilities#fastSHA512(File)}.
 */
public class EncryptionUtilities_fastSHA512_4_SBDTest {

    @Test
    public void testFastSHA512() throws IOException, NoSuchAlgorithmException {
        // ----- Part 1: verify correct hash for a real file -----
        // Create a temporary file with known content
        File tempFile = Files.createTempFile("fastSHA512Test", ".txt").toFile();
        try (FileOutputStream out = new FileOutputStream(tempFile)) {
            byte[] data = "The quick brown fox jumps over the lazy dog".getBytes("UTF-8");
            out.write(data);
        }

        // Compute expected SHA‑512 using the JDK MessageDigest
        MessageDigest md = MessageDigest.getInstance("SHA-512");
        byte[] expectedBytes = md.digest(Files.readAllBytes(tempFile.toPath()));
        String expectedHex = toHex(expectedBytes);

        // Call the method under test
        String actualHex = EncryptionUtilities.fastSHA512(tempFile);
        // EncryptionUtilities returns upper‑case hex; normalise to lower‑case for comparison
        if (actualHex != null) {
            actualHex = actualHex.toLowerCase();
        }

        // Verify the hash matches
        assertEquals("SHA‑512 hash should match the JDK calculation", expectedHex, actualHex);

        // Clean up the temporary file
        assertTrue("Temp file should be deleted", tempFile.delete());

        // ----- Part 2: verify handling of a non‑existent file -----
        File missingFile = new File(tempFile.getParentFile(),
                "nonexistent_" + System.nanoTime());
        assertFalse("File must not exist before test", missingFile.exists());

        String resultForMissing = EncryptionUtilities.fastSHA512(missingFile);
        assertNull("fastSHA512 should return null when the file cannot be read", resultForMissing);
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
