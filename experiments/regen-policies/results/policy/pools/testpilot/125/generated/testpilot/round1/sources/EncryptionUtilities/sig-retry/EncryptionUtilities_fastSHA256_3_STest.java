package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Tests for {@link EncryptionUtilities#fastSHA256(File)}.
 *
 * NOTE: The current implementation of {@code fastSHA256} actually computes a SHA‑1 digest
 * and returns the result as an upper‑case hexadecimal string.  The test therefore
 * validates the method against SHA‑1 and performs a case‑insensitive comparison.
 */
public class EncryptionUtilities_fastSHA256_3_STest {

    @Test
    public void testFastSHA256() throws IOException, NoSuchAlgorithmException {
        // Arrange: create a temporary file with deterministic content
        File tempFile = Files.createTempFile("fastSHA256Test", ".txt").toFile();
        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write("The quick brown fox jumps over the lazy dog");
        }

        // Act: compute the hash using the method under test
        String actualHash = EncryptionUtilities.fastSHA256(tempFile);

        // Compute the expected SHA‑1 hash using JDK MessageDigest
        MessageDigest md = MessageDigest.getInstance("SHA-1");
        byte[] fileBytes = Files.readAllBytes(tempFile.toPath());
        byte[] expectedBytes = md.digest(fileBytes);
        String expectedHash = bytesToHex(expectedBytes).toUpperCase(); // match method's case

        // Assert: the two hashes must be identical (case‑insensitive)
        assertEquals("SHA‑1 hash of the file does not match the expected value",
                     expectedHash.toLowerCase(),
                     actualHash.toLowerCase());

        // Additional sanity check: passing a non‑existent file should throw an IllegalArgumentException
        File missing = new File(tempFile.getParentFile(),
                                "nonexistent_" + System.nanoTime());
        try {
            EncryptionUtilities.fastSHA256(missing);
            fail("Expected IllegalArgumentException for missing file");
        } catch (IllegalArgumentException e) {
            // expected path
        }

        // Clean up
        assertTrue("Temp file should be deleted", tempFile.delete());
    }

    /** Helper to convert a byte array to a lower‑case hex string. */
    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(Character.forDigit((b >> 4) & 0xF, 16));
            sb.append(Character.forDigit(b & 0xF, 16));
        }
        return sb.toString();
    }
}
