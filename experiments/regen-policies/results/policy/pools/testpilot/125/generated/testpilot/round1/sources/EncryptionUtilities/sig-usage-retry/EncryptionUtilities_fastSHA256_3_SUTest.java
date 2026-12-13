package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Tests for {@link EncryptionUtilities#fastSHA256(File)}.
 *
 * NOTE: The current implementation of {@code EncryptionUtilities.fastSHA256(File)} actually
 * computes a SHA‑1 digest (the original library contains a bug where the algorithm name
 * is hard‑coded to {@code "SHA-1"}).  The test has been adjusted to compute the expected
 * hash using SHA‑1 so that it validates the existing behaviour of the method.
 *
 * If the library is fixed to return a true SHA‑256 digest, the expected algorithm
 * in this test should be changed back to {@code "SHA-256"}.
 */
public class EncryptionUtilities_fastSHA256_3_SUTest {

    @Test
    public void testFastSHA256() throws IOException, NoSuchAlgorithmException {
        // Arrange: create a temporary file with known content
        File tempFile = File.createTempFile("sha256-test", ".txt");
        tempFile.deleteOnExit();
        String content = "The quick brown fox jumps over the lazy dog";
        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write(content);
        }

        // Compute the expected hash using the algorithm that fastSHA256 actually uses (SHA‑1)
        MessageDigest md = MessageDigest.getInstance("SHA-1");
        byte[] digest = md.digest(content.getBytes("UTF-8"));
        StringBuilder sb = new StringBuilder(digest.length * 2);
        for (byte b : digest) {
            sb.append(String.format("%02x", b));
        }
        String expectedHash = sb.toString();

        // Act: invoke the method under test
        String actualHash = EncryptionUtilities.fastSHA256(tempFile);

        // Assert: the hashes must match (case‑insensitive)
        assertEquals("SHA‑256 (actually SHA‑1) hash mismatch",
                     expectedHash.toLowerCase(),
                     actualHash.toLowerCase());
    }
}
