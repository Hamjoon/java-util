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
 * Tests for {@link EncryptionUtilities#fastMD5(java.io.File)}.
 */
public class EncryptionUtilities_fastMD5_1_SBTest {

    @Test
    public void testFastMD5() throws IOException, NoSuchAlgorithmException {
        // ----- Part 1: verify correct MD5 for an existing file -----
        // Create a temporary file with known content
        File tempFile = Files.createTempFile("fastMD5Test", ".txt").toFile();
        try (FileOutputStream out = new FileOutputStream(tempFile)) {
            byte[] data = "The quick brown fox jumps over the lazy dog".getBytes("UTF-8");
            out.write(data);
        }

        // Compute expected MD5 using the JDK MessageDigest
        MessageDigest md = MessageDigest.getInstance("MD5");
        byte[] expectedDigest = md.digest(Files.readAllBytes(tempFile.toPath()));
        String expectedHex = toHexString(expectedDigest); // lower‑case

        // Call the method under test (convert result to lower‑case for comparison)
        String actualHex = EncryptionUtilities.fastMD5(tempFile);
        if (actualHex != null) {
            actualHex = actualHex.toLowerCase();
        }

        // Verify the result matches the expected value
        assertEquals("MD5 hash of the temporary file should match the JDK calculation",
                     expectedHex, actualHex);

        // ----- Part 2: verify null is returned for a non‑existent file -----
        File missingFile = new File(tempFile.getParentFile(),
                                    "nonexistent_" + System.nanoTime() + ".dat");
        assertFalse("The test file must not exist", missingFile.exists());

        String missingResult = EncryptionUtilities.fastMD5(missingFile);
        assertNull("fastMD5 should return null when the file does not exist", missingResult);
    }

    /** Helper that converts a byte array to a lower‑case hex string. */
    private static String toHexString(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(Character.forDigit((b >> 4) & 0xF, 16));
            sb.append(Character.forDigit(b & 0xF, 16));
        }
        return sb.toString();
    }
}
