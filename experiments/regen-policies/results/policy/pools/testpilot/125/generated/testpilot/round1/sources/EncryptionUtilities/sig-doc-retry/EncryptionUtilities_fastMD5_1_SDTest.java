package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class EncryptionUtilities_fastMD5_1_SDTest {

    @Test
    public void testFastMD5() throws IOException, NoSuchAlgorithmException {
        // ----- Arrange -----
        // Create a temporary file with known content
        Path tempPath = Files.createTempFile("md5test", ".txt");
        File tempFile = tempPath.toFile();
        String content = "The quick brown fox jumps over the lazy dog";
        Files.write(tempPath, content.getBytes());

        // Compute the expected MD5 using the standard JDK MessageDigest
        MessageDigest md = MessageDigest.getInstance("MD5");
        byte[] digest = md.digest(content.getBytes());
        StringBuilder sb = new StringBuilder(32);
        for (byte b : digest) {
            sb.append(String.format("%02x", b));
        }
        // EncryptionUtilities.fastMD5 returns an upper‑case hex string, so normalise the expected value
        String expectedMd5 = sb.toString().toUpperCase();

        // ----- Act -----
        String actualMd5 = EncryptionUtilities.fastMD5(tempFile);
        // Also test the behaviour for a non‑existent file
        File missingFile = new File(tempFile.getParentFile(), "does_not_exist_12345.tmp");
        String missingResult = EncryptionUtilities.fastMD5(missingFile);

        // ----- Assert -----
        assertEquals("MD5 hash should match the expected value", expectedMd5, actualMd5);
        assertNull("fastMD5 should return null for a file that cannot be read", missingResult);

        // Clean up
        Files.deleteIfExists(tempPath);
    }
}
