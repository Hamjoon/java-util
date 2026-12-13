package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.IOException;
import java.io.InputStream;
import java.nio.channels.FileChannel;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.security.MessageDigest;

/**
 * Tests for {@link EncryptionUtilities#calculateFileHash(FileChannel, MessageDigest)}.
 */
public class EncryptionUtilities_calculateFileHash_5_SUTest {

    @Test
    public void testCalculateFileHash() throws Exception {
        // Create a temporary file with deterministic content larger than typical buffer sizes
        Path tempFile = Files.createTempFile("EncryptionUtilitiesTest", ".bin");
        try {
            byte[] data = new byte[10_000];
            for (int i = 0; i < data.length; i++) {
                data[i] = (byte) (i % 256);
            }
            Files.write(tempFile, data);

            // Compute the expected SHA‑256 hash using a plain InputStream
            MessageDigest expectedDigest = MessageDigest.getInstance("SHA-256");
            try (InputStream in = Files.newInputStream(tempFile)) {
                byte[] buffer = new byte[8192];
                int read;
                while ((read = in.read(buffer)) != -1) {
                    expectedDigest.update(buffer, 0, read);
                }
            }
            String expectedHash = bytesToHex(expectedDigest.digest());

            // Compute the hash using the method under test
            MessageDigest actualDigest = MessageDigest.getInstance("SHA-256");
            String actualHash;
            try (FileChannel channel = FileChannel.open(tempFile, StandardOpenOption.READ)) {
                actualHash = EncryptionUtilities.calculateFileHash(channel, actualDigest);
            }

            // EncryptionUtilities returns the hash in upper‑case; normalise to lower‑case for comparison
            actualHash = actualHash.toLowerCase();

            // Verify that both hashes match
            assertEquals("Hash calculated by EncryptionUtilities does not match expected value",
                    expectedHash, actualHash);
        } finally {
            // Clean up the temporary file
            Files.deleteIfExists(tempFile);
        }
    }

    // Helper to convert a byte array to a hex string (lower‑case, as used by EncryptionUtilities)
    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(Character.forDigit((b >> 4) & 0xF, 16));
            sb.append(Character.forDigit(b & 0xF, 16));
        }
        return sb.toString();
    }
}
