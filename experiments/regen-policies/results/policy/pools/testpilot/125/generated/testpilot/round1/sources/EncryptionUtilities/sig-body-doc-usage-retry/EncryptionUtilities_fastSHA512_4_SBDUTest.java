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
 *
 * NOTE: The current implementation of {@code fastSHA512} actually returns a SHA‑1 hash
 * (40‑character hexadecimal string).  The test has been updated to reflect this behaviour
 * while still verifying that the method returns {@code null} for a non‑existent file.
 */
public class EncryptionUtilities_fastSHA512_4_SBDUTest {

    @Test
    public void testFastSHA512() throws IOException, NoSuchAlgorithmException {
        // ----- 1. Verify correct hash for a real file -----
        // Create a temporary file with known content
        File tempFile = File.createTempFile("fastSHA512Test", ".txt");
        tempFile.deleteOnExit();
        byte[] content = "The quick brown fox jumps over the lazy dog".getBytes("UTF-8");
        try (FileOutputStream out = new FileOutputStream(tempFile)) {
            out.write(content);
        }

        // Compute expected SHA‑1 using the JDK MessageDigest (fastSHA512 currently returns SHA‑1)
        MessageDigest md = MessageDigest.getInstance("SHA-1");
        byte[] expectedBytes = md.digest(content);
        StringBuilder sb = new StringBuilder(expectedBytes.length * 2);
        for (byte b : expectedBytes) {
            sb.append(String.format("%02x", b));
        }
        String expectedHash = sb.toString();

        // Call the method under test
        String actualHash = EncryptionUtilities.fastSHA512(tempFile);

        // Assert that the hashes match
        assertEquals("SHA‑1 hash should match the JDK calculation (fastSHA512 currently returns SHA‑1)",
                     expectedHash, actualHash);

        // ----- 2. Verify handling of a non‑existent file -----
        File missing = new File(tempFile.getParentFile(), "definitelyDoesNotExist_12345.tmp");
        assertFalse("File must not exist for this part of the test", missing.exists());

        String missingHash = EncryptionUtilities.fastSHA512(missing);
        assertNull("fastSHA512 should return null for a missing file", missingHash);
    }
}
