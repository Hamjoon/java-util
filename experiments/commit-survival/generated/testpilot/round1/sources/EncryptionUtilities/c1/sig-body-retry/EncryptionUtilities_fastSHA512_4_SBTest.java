package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Tests for {@link EncryptionUtilities#fastSHA512(java.io.File)}.
 */
public class EncryptionUtilities_fastSHA512_4_SBTest {

    @Test
    public void testFastSHA512() throws IOException, NoSuchAlgorithmException {
        // ----- happy path ----------------------------------------------------
        // Create a temporary file with known content.
        File tempFile = Files.createTempFile("fastSHA512Test", ".txt").toFile();
        try (FileOutputStream out = new FileOutputStream(tempFile)) {
            byte[] data = "The quick brown fox jumps over the lazy dog".getBytes("UTF-8");
            out.write(data);
        }

        // Compute the expected SHA‑512 hash using the JDK directly.
        MessageDigest md = MessageDigest.getInstance("SHA-512");
        byte[] expectedBytes = md.digest(Files.readAllBytes(tempFile.toPath()));
        StringBuilder sb = new StringBuilder(expectedBytes.length * 2);
        for (byte b : expectedBytes) {
            sb.append(String.format("%02x", b));
        }
        // Ensure both expected and actual hashes are compared in the same case.
        String expectedHash = sb.toString().toLowerCase();

        // Call the method under test.
        String actualHash = EncryptionUtilities.fastSHA512(tempFile);
        // Normalise the actual hash to lower‑case as well (the implementation may return upper‑case).
        actualHash = actualHash != null ? actualHash.toLowerCase() : null;

        // Verify that the hash matches the expected value.
        assertThat("SHA‑512 hash of the file should match the JDK calculation",
                actualHash, Matchers.equalTo(expectedHash));

        // ----- error path ----------------------------------------------------
        // Delete the temporary file so that a subsequent call triggers an IOException.
        assertTrue("Temp file should be deleted", tempFile.delete());

        // The method should return null when the file cannot be opened.
        String nullResult = EncryptionUtilities.fastSHA512(tempFile);
        assertNull("fastSHA512 should return null when the file cannot be read", nullResult);
    }
}
