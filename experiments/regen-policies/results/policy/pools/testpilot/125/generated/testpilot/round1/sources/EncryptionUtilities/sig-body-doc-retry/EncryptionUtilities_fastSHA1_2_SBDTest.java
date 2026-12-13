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
 * Tests for {@link EncryptionUtilities#fastSHA1(File)}.
 */
public class EncryptionUtilities_fastSHA1_2_SBDTest {

    @Test
    public void testFastSHA1() throws IOException, NoSuchAlgorithmException {
        // ----- 1. Positive case: hash of a real file -----
        // Create a temporary file with known content
        File tempFile = File.createTempFile("fastSHA1Test", ".txt");
        try {
            byte[] content = "The quick brown fox jumps over the lazy dog".getBytes("UTF-8");
            Files.write(tempFile.toPath(), content);

            // Compute expected SHA‑1 using the JDK MessageDigest
            MessageDigest md = MessageDigest.getInstance("SHA-1");
            byte[] expectedBytes = md.digest(content);
            // EncryptionUtilities.fastSHA1 returns an upper‑case hex string,
            // so we normalise the expected value to upper‑case as well.
            String expectedHex = toHex(expectedBytes).toUpperCase();

            // Call the method under test
            String actualHex = EncryptionUtilities.fastSHA1(tempFile);

            // Verify the hash matches
            assertEquals("SHA‑1 hash of the temporary file should match the JDK calculation",
                         expectedHex, actualHex);
        } finally {
            // Ensure the temporary file is deleted
            tempFile.delete();
        }

        // ----- 2. Negative case: non‑existent file returns null -----
        File missing = new File("this_file_should_not_exist_12345.tmp");
        // Guard against accidental existence
        if (missing.exists()) {
            missing.delete();
        }
        assertNull("fastSHA1 should return null when the file does not exist",
                   EncryptionUtilities.fastSHA1(missing));
    }

    /** Helper to convert a byte array to a lower‑case hexadecimal string. */
    private static String toHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(Character.forDigit((b >> 4) & 0xF, 16));
            sb.append(Character.forDigit(b & 0xF, 16));
        }
        return sb.toString();
    }
}
