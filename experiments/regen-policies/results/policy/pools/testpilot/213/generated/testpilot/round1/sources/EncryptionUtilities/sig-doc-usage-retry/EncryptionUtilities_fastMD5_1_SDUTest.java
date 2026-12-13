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
 * Tests for {@link EncryptionUtilities#fastMD5(File)}.
 */
public class EncryptionUtilities_fastMD5_1_SDUTest {

    @Test
    public void testFastMD5() throws IOException, NoSuchAlgorithmException {
        // ----- 1. Prepare a temporary file with known content -----
        File tempFile = Files.createTempFile("fastMD5Test", ".txt").toFile();
        try {
            String content = "The quick brown fox jumps over the lazy dog";
            Files.write(tempFile.toPath(), content.getBytes());

            // ----- 2. Compute the expected MD5 using JDK MessageDigest -----
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] digest = md.digest(content.getBytes());

            // Convert to hex string in the same case as EncryptionUtilities (uppercase)
            StringBuilder sb = new StringBuilder(digest.length * 2);
            for (byte b : digest) {
                sb.append(String.format("%02X", b)); // uppercase hex
            }
            String expected = sb.toString();

            // ----- 3. Invoke the method under test -----
            String actual = EncryptionUtilities.fastMD5(tempFile);

            // ----- 4. Verify the result -----
            assertNotNull("fastMD5 should not return null for a readable file", actual);
            assertEquals("MD5 hash does not match the expected value", expected, actual);

            // ----- 5. Verify behaviour for a non‑existent file -----
            File missing = new File(tempFile.getParentFile(), "does-not-exist-12345.tmp");
            assertFalse("The test file must not exist", missing.exists());
            assertNull("fastMD5 should return null for a non‑existent file", EncryptionUtilities.fastMD5(missing));

        } finally {
            // Clean up the temporary file
            tempFile.delete();
        }
    }
}
