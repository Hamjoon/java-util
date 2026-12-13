package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.nio.file.Files;
import java.security.MessageDigest;

/**
 * Tests for {@link EncryptionUtilities#fastMD5(File)}.
 */
public class EncryptionUtilities_fastMD5_1_STest {

    @Test
    public void testFastMD5() throws Exception {
        // ----- Arrange: create a temporary file with known content -----
        File tempFile = File.createTempFile("fastMD5Test", ".txt");
        tempFile.deleteOnExit();

        String content = "The quick brown fox jumps over the lazy dog";
        Files.write(tempFile.toPath(), content.getBytes("UTF-8"));

        // ----- Compute the expected MD5 using the JDK MessageDigest -----
        MessageDigest md = MessageDigest.getInstance("MD5");
        byte[] digest = md.digest(content.getBytes("UTF-8"));
        // Produce a hex string in the same case as EncryptionUtilities.fastMD5 returns (uppercase)
        String expected = String.format("%032X", new java.math.BigInteger(1, digest));

        // ----- Act: invoke the method under test -----
        String actual = EncryptionUtilities.fastMD5(tempFile);

        // ----- Assert: verify the result matches the expected hash -----
        assertNotNull("fastMD5 should not return null for an existing file", actual);
        // Use case‑insensitive comparison to be robust against implementation changes
        assertTrue("MD5 hash returned by fastMD5 does not match the expected value",
                expected.equalsIgnoreCase(actual));

        // ----- Additional check: behavior when the file does not exist -----
        File missingFile = new File(tempFile.getParentFile(),
                "nonexistent_" + System.nanoTime() + ".txt");
        try {
            String missingResult = EncryptionUtilities.fastMD5(missingFile);
            // The contract of fastMD5 is not documented here; accept null or empty string.
            assertTrue("Result for a missing file should be null or empty",
                    missingResult == null || missingResult.isEmpty());
        } catch (Exception ignored) {
            // Any exception is also acceptable for a missing file.
        }
    }
}
