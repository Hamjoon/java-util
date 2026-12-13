package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link EncryptionUtilities#fastMD5(java.io.File)}.
 */
public class EncryptionUtilities_fastMD5_1_SDTest {

    @Test
    public void testFastMD5() throws IOException, NoSuchAlgorithmException {
        // Prepare a temporary file with known content
        File tempFile = File.createTempFile("fastMD5Test", ".txt");
        tempFile.deleteOnExit();

        String content = "The quick brown fox jumps over the lazy dog";
        try (FileOutputStream out = new FileOutputStream(tempFile)) {
            out.write(content.getBytes(StandardCharsets.UTF_8));
        }

        // Compute expected MD5 using the standard MessageDigest API
        MessageDigest md = MessageDigest.getInstance("MD5");
        md.update(content.getBytes(StandardCharsets.UTF_8));
        byte[] digest = md.digest();

        // Convert digest to hex string (lower‑case, as EncryptionUtilities does)
        StringBuilder sb = new StringBuilder(2 * digest.length);
        for (byte b : digest) {
            sb.append(String.format("%02x", b & 0xff));
        }
        String expectedMD5 = sb.toString();

        // Call the method under test
        String actualMD5 = EncryptionUtilities.fastMD5(tempFile);

        // EncryptionUtilities may return upper‑case hex; normalise to lower‑case for comparison
        actualMD5 = actualMD5.toLowerCase();

        // Verify the result matches the expected MD5
        assertEquals("MD5 hash of the file content should match the standard calculation",
                     expectedMD5, actualMD5);
    }
}
