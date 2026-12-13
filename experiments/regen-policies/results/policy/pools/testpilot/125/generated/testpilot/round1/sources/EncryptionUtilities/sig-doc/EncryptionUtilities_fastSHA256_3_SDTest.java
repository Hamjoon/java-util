package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Tests for {@link EncryptionUtilities#fastSHA256(File)}.
 */
public class EncryptionUtilities_fastSHA256_3_SDTest {

    @Test
    public void testFastSHA256() throws IOException, NoSuchAlgorithmException {
        // ----- 1. Prepare a temporary file with known content -----
        File tempFile = File.createTempFile("fastSHA256Test", ".txt");
        tempFile.deleteOnExit();
        byte[] data = "The quick brown fox jumps over the lazy dog".getBytes("UTF-8");
        try (FileOutputStream out = new FileOutputStream(tempFile)) {
            out.write(data);
        }

        // ----- 2. Compute the expected SHA‑256 hash using JDK MessageDigest -----
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        byte[] digest = md.digest(data);
        StringBuilder sb = new StringBuilder(digest.length * 2);
        for (byte b : digest) {
            sb.append(String.format("%02x", b));
        }
        String expectedHash = sb.toString();

        // ----- 3. Call the method under test -----
        String actualHash = EncryptionUtilities.fastSHA256(tempFile);

        // ----- 4. Verify the hash matches the expected value -----
        assertThat("Hash of the temporary file should match the JDK computed hash",
                actualHash, Matchers.equalTo(expectedHash));

        // ----- 5. Verify behaviour when the file cannot be read (e.g., does not exist) -----
        File nonExistent = new File(tempFile.getParentFile(), "nonexistent_" + System.nanoTime());
        assertFalse("File should not exist", nonExistent.exists());

        String nullResult = EncryptionUtilities.fastSHA256(nonExistent);
        assertNull("fastSHA256 should return null for a non‑readable file", nullResult);
    }
}
