package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.File;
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
        // ----- Arrange: create a temporary file with known content -----
        File tempFile = Files.createTempFile("fastMD5Test", ".txt").toFile();
        try {
            byte[] content = "The quick brown fox jumps over the lazy dog".getBytes("UTF-8");
            Files.write(tempFile.toPath(), content);

            // ----- Compute expected MD5 using standard MessageDigest -----
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] digest = md.digest(content);
            StringBuilder sb = new StringBuilder(2 * digest.length);
            for (byte b : digest) {
                sb.append(String.format("%02x", b & 0xff));
            }
            String expectedMd5 = sb.toString();

            // ----- Act: invoke the method under test -----
            String actualMd5 = EncryptionUtilities.fastMD5(tempFile);

            // ----- Assert: verify the hash matches the expected value -----
            assertNotNull("fastMD5 should not return null for an existing readable file", actualMd5);
            assertThat("MD5 hash should match the standard calculation", actualMd5, Matchers.equalToIgnoringCase(expectedMd5));

            // ----- Additional check: non‑existent file should yield null -----
            File nonExistent = new File(tempFile.getParentFile(), "does_not_exist_12345.tmp");
            assertFalse("File must not exist for the negative case", nonExistent.exists());
            String nullResult = EncryptionUtilities.fastMD5(nonExistent);
            assertNull("fastMD5 should return null when the file cannot be opened", nullResult);
        } finally {
            // Clean up the temporary file
            tempFile.delete();
        }
    }
}
