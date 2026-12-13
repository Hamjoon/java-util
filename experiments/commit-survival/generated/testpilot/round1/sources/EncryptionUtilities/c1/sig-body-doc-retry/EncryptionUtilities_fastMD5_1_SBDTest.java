package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.math.BigInteger;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class EncryptionUtilities_fastMD5_1_SBDTest {

    @Test
    public void testFastMD5() throws IOException, NoSuchAlgorithmException {
        // ----- Part 1: verify correct MD5 for a real file -----
        // Create a temporary file with known content
        File tempFile = Files.createTempFile("md5test", ".txt").toFile();
        try (FileOutputStream out = new FileOutputStream(tempFile)) {
            byte[] data = "The quick brown fox jumps over the lazy dog".getBytes("UTF-8");
            out.write(data);
        }

        // Compute expected MD5 using the standard MessageDigest API
        MessageDigest md = MessageDigest.getInstance("MD5");
        byte[] fileBytes = Files.readAllBytes(tempFile.toPath());
        byte[] digest = md.digest(fileBytes);
        // EncryptionUtilities.fastMD5 returns an upper‑case hex string, so we normalise the expected value
        String expectedMd5 = String.format("%032x", new BigInteger(1, digest)).toUpperCase();

        // Use the method under test
        String actualMd5 = EncryptionUtilities.fastMD5(tempFile);
        assertEquals("MD5 hash should match the standard calculation", expectedMd5, actualMd5);

        // Clean up the temporary file
        assertTrue("Temp file should be deleted", tempFile.delete());

        // ----- Part 2: verify null is returned for a non‑existent file -----
        File missingFile = new File("this_file_does_not_exist_12345.tmp");
        assertFalse("File must not exist for this part of the test", missingFile.exists());

        String resultForMissing = EncryptionUtilities.fastMD5(missingFile);
        assertNull("fastMD5 should return null when an IOException occurs", resultForMissing);
    }
}
