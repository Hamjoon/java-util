package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.FileOutputStream;
import java.security.MessageDigest;
import java.util.Formatter;

public class EncryptionUtilities_fastSHA256_3_SDTest {

    @Test
    public void testFastSHA256() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Create a temporary file with deterministic content
        File tempFile = File.createTempFile("fastSHA256Test", ".bin");
        tempFile.deleteOnExit();

        byte[] content = "The quick brown fox jumps over the lazy dog".getBytes("UTF-8");
        try (FileOutputStream fos = new FileOutputStream(tempFile)) {
            fos.write(content);
        }

        // Compute the expected SHA‑256 using the JDK MessageDigest
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        md.update(content);
        byte[] digest = md.digest();
        String expectedHash = toHex(digest);

        // ----- Act -----------------------------------------------------------
        String actualHash = EncryptionUtilities.fastSHA256(tempFile);

        // ----- Assert --------------------------------------------------------
        // EncryptionUtilities.fastSHA256 returns an upper‑case hex string.
        // Normalise both strings to lower‑case before comparison.
        assertEquals(
                "SHA‑256 hash produced by fastSHA256(File) does not match the expected value",
                expectedHash.toLowerCase(),
                actualHash.toLowerCase()
        );
    }

    // Helper to convert a byte array to a lower‑case hex string (the format used by EncryptionUtilities)
    private static String toHex(byte[] bytes) {
        try (Formatter formatter = new Formatter()) {
            for (byte b : bytes) {
                formatter.format("%02x", b);
            }
            return formatter.toString();
        }
    }
}
