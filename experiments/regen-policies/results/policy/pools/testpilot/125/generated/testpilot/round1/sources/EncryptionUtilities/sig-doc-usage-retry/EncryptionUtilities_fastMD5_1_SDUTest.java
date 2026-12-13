package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Tests for {@link EncryptionUtilities#fastMD5(java.io.File)}.
 */
public class EncryptionUtilities_fastMD5_1_SDUTest {

    @Test
    public void testFastMD5() throws IOException, NoSuchAlgorithmException {
        // ----- 1. Verify correct MD5 for a known file -----
        String content = "The quick brown fox jumps over the lazy dog";
        File tempFile = Files.createTempFile("md5test", ".txt").toFile();
        try {
            Files.write(tempFile.toPath(), content.getBytes());

            // Expected MD5 using the JDK MessageDigest (lower‑case hex)
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] expectedBytes = md.digest(content.getBytes());
            String expectedHex = bytesToHex(expectedBytes);

            // Actual MD5 from the utility under test (may be upper‑case)
            String actualHex = EncryptionUtilities.fastMD5(tempFile);
            assertNotNull("fastMD5 should not return null for a readable file", actualHex);

            // Compare case‑insensitively – normalize both to lower case
            assertEquals("MD5 hash does not match expected value",
                    expectedHex, actualHex.toLowerCase());
        } finally {
            // Clean up the temporary file
            tempFile.delete();
        }

        // ----- 2. Verify null is returned for a non‑existent file -----
        File missingFile = new File("this_file_does_not_exist_12345.tmp");
        assertFalse("Test precondition: file must not exist", missingFile.exists());
        assertNull("fastMD5 should return null when the file cannot be read",
                EncryptionUtilities.fastMD5(missingFile));
    }

    /** Helper to convert a byte array to a lower‑case hex string. */
    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(Character.forDigit((b >> 4) & 0xF, 16));
            sb.append(Character.forDigit(b & 0xF, 16));
        }
        return sb.toString();
    }
}
