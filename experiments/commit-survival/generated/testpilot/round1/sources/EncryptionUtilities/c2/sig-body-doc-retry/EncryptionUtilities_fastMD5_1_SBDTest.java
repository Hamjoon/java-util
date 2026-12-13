package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;

import java.io.File;
import java.io.FileWriter;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.security.MessageDigest;

import static org.junit.Assert.*;

public class EncryptionUtilities_fastMD5_1_SBDTest {

    @Test
    public void testFastMD5() throws Exception {
        // ---------- happy path ----------
        // Create a temporary file with known content
        File tempFile = Files.createTempFile("md5test", ".txt").toFile();
        tempFile.deleteOnExit();

        String content = "The quick brown fox jumps over the lazy dog";
        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write(content);
        }

        // Compute expected MD5 using the JDK MessageDigest
        MessageDigest md = MessageDigest.getInstance("MD5");
        byte[] digest = md.digest(content.getBytes(StandardCharsets.UTF_8));
        String expected = String.format("%032x", new BigInteger(1, digest));

        // Call the method under test
        String actual = EncryptionUtilities.fastMD5(tempFile);
        // fastMD5 may return upper‑case hex; compare case‑insensitively
        assertEquals("MD5 hash should match the JDK calculation (case‑insensitive)",
                expected.toLowerCase(), actual.toLowerCase());

        // ---------- error handling ----------
        // Create a file that will cause an IOException when opened (e.g., a directory)
        File dir = Files.createTempDirectory("md5dir").toFile();
        dir.deleteOnExit();

        // fastMD5 should return null for a directory because opening a FileInputStream fails
        String resultForDir = EncryptionUtilities.fastMD5(dir);
        assertNull("fastMD5 should return null when an IOException occurs", resultForDir);
    }
}
