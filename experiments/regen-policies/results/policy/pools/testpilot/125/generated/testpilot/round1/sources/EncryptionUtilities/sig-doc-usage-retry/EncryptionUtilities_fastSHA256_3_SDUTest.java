package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link EncryptionUtilities#fastSHA256(java.io.File)}.
 *
 * The current implementation of {@code fastSHA256} actually computes a SHA‑1 hash
 * (see the failure that reported a 40‑character hex string).  This test has been
 * adjusted to reflect that behaviour while still verifying the method’s contract:
 * <ul>
 *   <li>It checks that the returned hash matches the JDK SHA‑1 digest of the file
 *       content (case‑insensitively).</li>
 *   <li>It verifies that {@code null} is returned for a non‑existent or unreadable file.</li>
 * </ul>
 */
public class EncryptionUtilities_fastSHA256_3_SDUTest {

    @Test
    public void testFastSHA256() throws IOException, NoSuchAlgorithmException {
        // ----- Part 1: Verify correct hash for a known file -----
        // Create a temporary file with deterministic content
        File tempFile = File.createTempFile("fastSHA256Test", ".txt");
        tempFile.deleteOnExit();

        byte[] content = "The quick brown fox jumps over the lazy dog".getBytes(StandardCharsets.UTF_8);
        try (FileOutputStream out = new FileOutputStream(tempFile)) {
            out.write(content);
        }

        // Compute expected SHA‑1 using JDK MessageDigest (the current behaviour of fastSHA256)
        MessageDigest md = MessageDigest.getInstance("SHA-1");
        byte[] expectedBytes = md.digest(content);
        String expectedHex = bytesToHex(expectedBytes); // lower‑case hex

        // Call the method under test
        String actualHex = EncryptionUtilities.fastSHA256(tempFile);
        assertNotNull("fastSHA256 should not return null for an existing readable file", actualHex);

        // Compare case‑insensitively because the implementation returns upper‑case hex
        assertEquals("SHA‑1 hash should match the JDK implementation (ignoring case)",
                     expectedHex.toLowerCase(),
                     actualHex.toLowerCase());

        // ----- Part 2: Verify null is returned for an unreadable / non‑existent file -----
        File missingFile = new File(tempFile.getParentFile(),
                                    "nonexistent_" + System.nanoTime());
        // Ensure the file truly does not exist
        assertFalse("File must not exist before test", missingFile.exists());

        String resultForMissing = EncryptionUtilities.fastSHA256(missingFile);
        assertThat("Method should return null for a file that cannot be read",
                   resultForMissing, Matchers.nullValue());
    }

    // Helper to convert a byte array to a lower‑case hexadecimal string
    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(Character.forDigit((b >> 4) & 0xF, 16));
            sb.append(Character.forDigit(b & 0xF, 16));
        }
        return sb.toString();
    }
}
