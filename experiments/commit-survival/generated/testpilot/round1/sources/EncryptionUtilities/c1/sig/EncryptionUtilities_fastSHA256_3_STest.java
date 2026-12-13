package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Tests for {@link EncryptionUtilities#fastSHA256(File)}.
 */
public class EncryptionUtilities_fastSHA256_3_STest {

    @Test
    public void testFastSHA256() throws IOException, NoSuchAlgorithmException {
        // Arrange: create a temporary file with known content
        File tempFile = File.createTempFile("fastSHA256Test", ".txt");
        tempFile.deleteOnExit();
        String content = "The quick brown fox jumps over the lazy dog";
        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write(content);
        }

        // Act: compute the hash using the method under test
        String actualHash = EncryptionUtilities.fastSHA256(tempFile);

        // Compute the expected hash using the JDK directly
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        byte[] digest = md.digest(Files.readAllBytes(tempFile.toPath()));
        StringBuilder sb = new StringBuilder(digest.length * 2);
        for (byte b : digest) {
            sb.append(String.format("%02x", b));
        }
        String expectedHash = sb.toString();

        // Assert: the hashes must match
        assertThat("fastSHA256 should return the correct SHA‑256 hex string",
                actualHash, is(equalToIgnoringCase(expectedHash)));

        // Additional sanity check: passing a non‑existent file should result in an IOException wrapped in a RuntimeException
        File missing = new File(tempFile.getParentFile(), "nonexistent_" + System.nanoTime());
        try {
            EncryptionUtilities.fastSHA256(missing);
            fail("Expected an exception for a missing file");
        } catch (RuntimeException e) {
            // The implementation may wrap the IOException; ensure the cause is an IOException
            assertThat(e.getCause(), instanceOf(IOException.class));
        }

        // Additional sanity check: passing null should throw a NullPointerException
        try {
            EncryptionUtilities.fastSHA256(null);
            fail("Expected NullPointerException for null argument");
        } catch (NullPointerException ignored) {
            // expected
        }
    }
}
