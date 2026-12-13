package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.io.FileWriter;
import java.security.MessageDigest;

/**
 * Tests for {@link EncryptionUtilities#fastSHA256(File)}.
 */
public class EncryptionUtilities_fastSHA256_3_STest {

    @Test
    public void testFastSHA256() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Create a temporary file with a known content.
        File tempFile = File.createTempFile("fastSHA256Test", ".txt");
        tempFile.deleteOnExit(); // ensure cleanup

        String content = "The quick brown fox jumps over the lazy dog";
        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write(content);
        }

        // Compute the expected SHA‑256 hash using the JDK MessageDigest.
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        byte[] expectedBytes = md.digest(content.getBytes("UTF-8"));
        StringBuilder sb = new StringBuilder(expectedBytes.length * 2);
        for (byte b : expectedBytes) {
            sb.append(String.format("%02x", b));
        }
        String expectedHash = sb.toString();

        // ----- Act -----------------------------------------------------------
        String actualHash = EncryptionUtilities.fastSHA256(tempFile);

        // ----- Assert --------------------------------------------------------
        assertNotNull("Hash should not be null", actualHash);
        // EncryptionUtilities.fastSHA256 may return upper‑case hex; normalize to lower‑case.
        assertEquals("SHA‑256 hash does not match expected value",
                     expectedHash,
                     actualHash.toLowerCase());
    }
}
