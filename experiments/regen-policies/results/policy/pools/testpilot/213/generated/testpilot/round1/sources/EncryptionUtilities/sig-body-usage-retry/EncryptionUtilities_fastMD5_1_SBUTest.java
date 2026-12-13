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
 * Tests for {@link EncryptionUtilities#fastMD5(File)}.
 */
public class EncryptionUtilities_fastMD5_1_SBUTest {

    @Test
    public void testFastMD5() throws IOException, NoSuchAlgorithmException {
        // ----- 1. Verify correct MD5 for a real file -----
        // Create a temporary file with deterministic content.
        File tempFile = Files.createTempFile("fastMD5Test", ".txt").toFile();
        try (FileOutputStream out = new FileOutputStream(tempFile)) {
            out.write("The quick brown fox jumps over the lazy dog".getBytes("UTF-8"));
        }

        // Compute the expected MD5 using the JDK MessageDigest.
        MessageDigest md = MessageDigest.getInstance("MD5");
        byte[] data = Files.readAllBytes(tempFile.toPath());
        byte[] digest = md.digest(data);
        StringBuilder sb = new StringBuilder(digest.length * 2);
        for (byte b : digest) {
            sb.append(String.format("%02x", b & 0xff));
        }
        String expected = sb.toString(); // lower‑case hex string

        // Call the method under test.
        String actual = EncryptionUtilities.fastMD5(tempFile);
        // fastMD5 returns an upper‑case hex string; normalise to lower case for comparison
        if (actual != null) {
            actual = actual.toLowerCase();
        }

        // Verify the result matches the expected value.
        assertEquals("MD5 hash of the temporary file should match the JDK calculation", expected, actual);

        // ----- 2. Verify handling of a non‑existent file -----
        File missing = new File(tempFile.getParentFile(), "definitelyDoesNotExist.tmp");
        assertFalse("File must not exist for the negative test", missing.exists());

        String missingResult = EncryptionUtilities.fastMD5(missing);
        assertNull("fastMD5 should return null when the file does not exist", missingResult);
    }
}
