package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.security.MessageDigest;

import static org.junit.Assert.*;

public class EncryptionUtilities_fastSHA1_2_SDTest {

    @Test
    public void testFastSHA1() throws Exception {
        // ----- Positive case: hash of a known file -----
        File tempFile = File.createTempFile("fastSHA1Test", ".txt");
        tempFile.deleteOnExit();

        byte[] content = "Hello World".getBytes("UTF-8");
        Files.write(tempFile.toPath(), content);

        // Compute expected SHA‑1 using JDK MessageDigest
        MessageDigest md = MessageDigest.getInstance("SHA-1");
        byte[] expectedDigest = md.digest(content);
        String expectedHex = bytesToHex(expectedDigest);

        // Call the method under test
        String actualHex = EncryptionUtilities.fastSHA1(tempFile);
        // EncryptionUtilities.fastSHA1 returns upper‑case hex; normalise to lower‑case for comparison
        if (actualHex != null) {
            actualHex = actualHex.toLowerCase();
        }

        assertEquals("SHA‑1 hash should match the expected value", expectedHex, actualHex);

        // ----- Negative case: file does not exist / cannot be read -----
        File missingFile = new File(tempFile.getParentFile(),
                "nonexistent_" + System.nanoTime() + ".txt");
        assertFalse("File should not exist before test", missingFile.exists());

        // The utility is documented to return null when the file cannot be read
        assertNull("fastSHA1 should return null for a missing file",
                EncryptionUtilities.fastSHA1(missingFile));
    }

    // Helper to convert a byte array to a lower‑case hex string
    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(Character.forDigit((b >> 4) & 0xF, 16));
            sb.append(Character.forDigit(b & 0xF, 16));
        }
        return sb.toString();
    }
}
