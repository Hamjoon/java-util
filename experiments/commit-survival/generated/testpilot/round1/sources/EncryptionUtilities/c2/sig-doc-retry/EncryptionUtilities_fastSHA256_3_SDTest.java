package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Tests for {@link EncryptionUtilities#fastSHA256(java.io.File)}.
 */
public class EncryptionUtilities_fastSHA256_3_SDTest {

    @Test
    public void testFastSHA256() throws IOException, NoSuchAlgorithmException {
        // ----- Arrange -------------------------------------------------------
        // Create a temporary file with deterministic content.
        File tempFile = File.createTempFile("fastSHA256Test", ".txt");
        tempFile.deleteOnExit();

        byte[] content = "The quick brown fox jumps over the lazy dog".getBytes("UTF-8");
        Files.write(tempFile.toPath(), content);

        // Compute the expected SHA‑256 using the JDK MessageDigest.
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        byte[] expectedDigest = md.digest(content);
        String expectedHex = bytesToHex(expectedDigest);

        // ----- Act -----------------------------------------------------------
        String actualHex = EncryptionUtilities.fastSHA256(tempFile);
        // Normalize case to match the expected lower‑case representation.
        actualHex = actualHex.toLowerCase();

        // ----- Assert ---------------------------------------------------------
        assertNotNull("Result should not be null", actualHex);
        assertEquals("SHA‑256 hash does not match expected value", expectedHex, actualHex);
    }

    // -----------------------------------------------------------------------
    // Helper to convert a byte array to a lower‑case hex string.
    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(Character.forDigit((b >> 4) & 0xF, 16));
            sb.append(Character.forDigit(b & 0xF, 16));
        }
        return sb.toString();
    }
}
