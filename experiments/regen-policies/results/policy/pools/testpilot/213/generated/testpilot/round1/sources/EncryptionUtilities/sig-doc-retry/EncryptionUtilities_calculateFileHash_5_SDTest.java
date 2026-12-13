package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.channels.FileChannel;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

import static org.junit.Assert.*;

public class EncryptionUtilities_calculateFileHash_5_SDTest {

    @Test
    public void testCalculateFileHash() throws IOException, NoSuchAlgorithmException {
        // Create temporary file with content larger than the internal 64KB buffer
        File tempFile = Files.createTempFile("hashTest", ".bin").toFile();
        tempFile.deleteOnExit();

        // Build data: repeat a pattern to exceed 70KB
        byte[] pattern = "The quick brown fox jumps over the lazy dog.".getBytes("UTF-8");
        int repetitions = (70 * 1024) / pattern.length + 1; // ensure >70KB
        byte[] data = new byte[repetitions * pattern.length];
        for (int i = 0; i < repetitions; i++) {
            System.arraycopy(pattern, 0, data, i * pattern.length, pattern.length);
        }

        // Write data to the temp file
        Files.write(tempFile.toPath(), data);

        // Compute expected hash directly using MessageDigest
        MessageDigest expectedDigest = MessageDigest.getInstance("SHA-256");
        expectedDigest.update(data);
        String expectedHash = toHex(expectedDigest.digest());

        // Compute hash using the method under test
        String actualHash;
        try (RandomAccessFile raf = new RandomAccessFile(tempFile, "r");
             FileChannel channel = raf.getChannel()) {
            MessageDigest testDigest = MessageDigest.getInstance("SHA-256");
            actualHash = EncryptionUtilities.calculateFileHash(channel, testDigest);
        }

        // Verify that both hashes match (case‑insensitive comparison)
        assertEquals("Hash computed by calculateFileHash should match direct digest",
                expectedHash.toLowerCase(),
                actualHash.toLowerCase());
    }

    // Helper to convert a byte array to a hex string (lower‑case)
    private static String toHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(Character.forDigit((b >> 4) & 0xF, 16));
            sb.append(Character.forDigit(b & 0xF, 16));
        }
        return sb.toString();
    }
}
