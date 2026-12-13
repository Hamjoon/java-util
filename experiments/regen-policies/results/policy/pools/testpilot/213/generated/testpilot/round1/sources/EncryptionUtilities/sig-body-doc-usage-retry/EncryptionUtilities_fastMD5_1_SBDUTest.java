package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;

/**
 * Tests for {@link EncryptionUtilities#fastMD5(File)}.
 */
public class EncryptionUtilities_fastMD5_1_SBDUTest {

    @Test
    public void testFastMD5() throws Exception {
        // ----- 1. Verify correct MD5 for a known file -----
        Path tempFile = Files.createTempFile("md5test", ".txt");
        try {
            // write deterministic content
            String content = "The quick brown fox jumps over the lazy dog";
            Files.write(tempFile, content.getBytes(StandardCharsets.UTF_8));

            // expected MD5 using the JDK MessageDigest (lower‑case hex)
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] digest = md.digest(Files.readAllBytes(tempFile));
            String expected = String.format("%032x", new BigInteger(1, digest));

            // actual value from the utility under test
            String actual = EncryptionUtilities.fastMD5(tempFile.toFile());

            // The utility may return upper‑case hex; compare case‑insensitively
            assertEquals("MD5 hash should match the expected value",
                         expected.toLowerCase(),
                         actual != null ? actual.toLowerCase() : null);
        } finally {
            // clean up the temporary file
            Files.deleteIfExists(tempFile);
        }

        // ----- 2. Verify that a non‑existent file yields null -----
        File missing = new File(tempFile.getParent().toFile(),
                "nonexistent_" + System.nanoTime() + ".tmp");
        assertFalse("The file must not exist for this part of the test", missing.exists());

        String resultForMissing = EncryptionUtilities.fastMD5(missing);
        assertNull("fastMD5 should return null when the file cannot be read", resultForMissing);
    }
}
