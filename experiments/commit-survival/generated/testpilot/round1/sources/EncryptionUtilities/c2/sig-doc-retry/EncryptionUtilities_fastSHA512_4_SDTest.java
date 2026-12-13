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
 * Tests for {@link EncryptionUtilities#fastSHA512(java.io.File)}.
 */
public class EncryptionUtilities_fastSHA512_4_SDTest {

    @Test
    public void testFastSHA512() throws IOException, NoSuchAlgorithmException {
        // ----- Arrange -------------------------------------------------------
        // Create a temporary file with deterministic content.
        File tempFile = File.createTempFile("fastSHA512Test", ".txt");
        tempFile.deleteOnExit(); // ensure cleanup if something goes wrong

        byte[] content = "The quick brown fox jumps over the lazy dog".getBytes(StandardCharsets.UTF_8);
        try (FileOutputStream out = new FileOutputStream(tempFile)) {
            out.write(content);
        }

        // Compute the expected SHA‑512 hash using the standard JDK MessageDigest.
        MessageDigest md = MessageDigest.getInstance("SHA-512");
        byte[] digest = md.digest(content);
        StringBuilder sb = new StringBuilder(digest.length * 2);
        for (byte b : digest) {
            sb.append(String.format("%02x", b));
        }
        String expectedHash = sb.toString();

        // ----- Act -----------------------------------------------------------
        String actualHash = EncryptionUtilities.fastSHA512(tempFile);

        // ----- Assert --------------------------------------------------------
        assertNotNull("Hash should not be null", actualHash);
        // EncryptionUtilities.fastSHA512 returns an upper‑case hex string.
        // Normalise both strings to lower case before comparison.
        assertEquals("SHA‑512 hash computed by fastSHA512 should match JDK result",
                     expectedHash.toLowerCase(),
                     actualHash.toLowerCase());
    }
}
