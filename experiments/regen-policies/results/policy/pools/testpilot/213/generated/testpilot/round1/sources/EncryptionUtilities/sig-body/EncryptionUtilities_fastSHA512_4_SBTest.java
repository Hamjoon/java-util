package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;

public class EncryptionUtilities_fastSHA512_4_SBTest {

    @Test
    public void testFastSHA512() throws IOException {
        // ----- 1. Prepare a temporary file with known content -----
        File tempFile = Files.createTempFile("sha512-test-", ".txt").toFile();
        try {
            String content = "The quick brown fox jumps over the lazy dog";
            Files.write(tempFile.toPath(), content.getBytes(StandardCharsets.UTF_8));

            // ----- 2. Compute the expected SHA‑512 hash using JDK MessageDigest -----
            String expectedHash = computeSHA512Hex(content.getBytes(StandardCharsets.UTF_8));

            // ----- 3. Invoke the method under test -----
            String actualHash = EncryptionUtilities.fastSHA512(tempFile);

            // ----- 4. Verify the hash matches -----
            assertEquals("SHA‑512 hash of the file should match the JDK calculation", expectedHash, actualHash);

            // ----- 5. Verify behaviour for a non‑existent file (null is expected) -----
            File missing = new File(tempFile.getParentFile(), "non‑existent‑file.tmp");
            assertFalse("File must not exist for this part of the test", missing.exists());
            assertNull("fastSHA512 should return null for a missing file", EncryptionUtilities.fastSHA512(missing));

        } finally {
            // ----- 6. Clean up -----
            tempFile.delete();
        }
    }

    /** Helper that returns the lower‑case hex representation of a SHA‑512 digest. */
    private static String computeSHA512Hex(byte[] data) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-512");
            byte[] digest = md.digest(data);
            // Convert to hex string (lower case)
            BigInteger bi = new BigInteger(1, digest);
            String hex = bi.toString(16);
            // Pad with leading zeros to ensure full 128‑character length
            return String.format("%0128s", hex).replace(' ', '0');
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-512 algorithm not available", e);
        }
    }
}
