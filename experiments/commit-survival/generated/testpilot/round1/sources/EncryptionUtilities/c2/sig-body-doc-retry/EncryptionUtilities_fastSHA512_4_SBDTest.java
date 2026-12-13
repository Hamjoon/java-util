package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.security.MessageDigest;

public class EncryptionUtilities_fastSHA512_4_SBDTest {

    @Test
    public void testFastSHA512() throws IOException {
        // ----- Prepare a temporary file with known content -----
        File tempFile = Files.createTempFile("sha512-test", ".txt").toFile();
        try {
            byte[] content = "The quick brown fox jumps over the lazy dog".getBytes("UTF-8");
            Files.write(tempFile.toPath(), content);

            // ----- Compute expected SHA‑512 using JDK MessageDigest -----
            MessageDigest md;
            try {
                md = MessageDigest.getInstance("SHA-512");
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            byte[] digest = md.digest(content);
            StringBuilder sb = new StringBuilder(digest.length * 2);
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            String expectedHash = sb.toString(); // lower‑case hex

            // ----- Call the method under test -----
            String actualHash = EncryptionUtilities.fastSHA512(tempFile);

            // ----- Verify the hash matches (case‑insensitive) -----
            assertEquals(
                "SHA‑512 hash of the file should match the JDK calculation (case‑insensitive)",
                expectedHash.toLowerCase(),
                actualHash == null ? null : actualHash.toLowerCase()
            );

            // ----- Verify behaviour when the file does not exist -----
            File nonExistent = new File(tempFile.getParentFile(),
                    "does-not-exist-" + System.nanoTime());
            assertFalse("File must not exist for this part of the test", nonExistent.exists());
            assertNull("fastSHA512 should return null for a missing file",
                    EncryptionUtilities.fastSHA512(nonExistent));

        } finally {
            // Clean up the temporary file
            tempFile.delete();
        }
    }
}
