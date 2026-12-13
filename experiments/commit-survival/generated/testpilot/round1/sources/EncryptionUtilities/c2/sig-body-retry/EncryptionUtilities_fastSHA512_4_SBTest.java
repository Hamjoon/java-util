package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Tests for {@link EncryptionUtilities#fastSHA512(java.io.File)}.
 */
public class EncryptionUtilities_fastSHA512_4_SBTest {

    @Test
    public void testFastSHA512() throws IOException, NoSuchAlgorithmException {
        // ----- Happy path: compute hash of a known file -----
        // Create a temporary file with deterministic content
        File tempFile = File.createTempFile("fastSHA512Test", ".txt");
        tempFile.deleteOnExit();

        byte[] content = "The quick brown fox jumps over the lazy dog".getBytes("UTF-8");
        try (FileOutputStream out = new FileOutputStream(tempFile)) {
            out.write(content);
        }

        // Compute expected SHA‑512 using JDK MessageDigest
        MessageDigest md = MessageDigest.getInstance("SHA-512");
        md.update(content);
        String expectedHash = toHex(md.digest());

        // Call the method under test
        String actualHash = EncryptionUtilities.fastSHA512(tempFile);
        assertNotNull("Hash should not be null for an existing readable file", actualHash);

        // The implementation returns the hex string in upper‑case; compare case‑insensitively
        assertEquals("Computed SHA‑512 hash does not match expected value",
                expectedHash.toLowerCase(),
                actualHash.toLowerCase());

        // ----- Error path: file that cannot be opened -----
        // Delete the file so that opening it will throw an IOException
        assertTrue("Failed to delete temporary file", tempFile.delete());

        String nullHash = EncryptionUtilities.fastSHA512(tempFile);
        assertNull("Method should return null when an IOException occurs", nullHash);
    }

    /** Helper to convert a byte array to a lower‑case hex string. */
    private static String toHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(Character.forDigit((b >> 4) & 0xF, 16));
            sb.append(Character.forDigit(b & 0xF, 16));
        }
        return sb.toString();
    }
}
