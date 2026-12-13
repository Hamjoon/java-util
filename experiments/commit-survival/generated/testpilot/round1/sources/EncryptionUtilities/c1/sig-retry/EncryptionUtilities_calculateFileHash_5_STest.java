package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;

import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

import static org.junit.Assert.assertEquals;

public class EncryptionUtilities_calculateFileHash_5_STest {

    @Test
    public void testCalculateFileHash() throws IOException, NoSuchAlgorithmException {
        // ----- Test with non‑empty file -----
        byte[] data = "Hello World".getBytes("UTF-8");
        Path nonEmptyPath = Files.createTempFile("hashTest", ".txt");
        Files.write(nonEmptyPath, data);

        MessageDigest md1 = MessageDigest.getInstance("SHA-256");
        md1.update(data);
        String expectedHash1 = toHex(md1.digest());

        try (FileChannel ch = FileChannel.open(nonEmptyPath, StandardOpenOption.READ)) {
            // EncryptionUtilities returns the hash in upper‑case; normalise to lower‑case for comparison
            String actualHash1 = EncryptionUtilities.calculateFileHash(ch, MessageDigest.getInstance("SHA-256")).toLowerCase();
            assertEquals("Hash of non‑empty file should match", expectedHash1, actualHash1);
        }

        // ----- Test with empty file -----
        Path emptyPath = Files.createTempFile("hashTestEmpty", ".txt");
        // No data written – file is empty

        MessageDigest md2 = MessageDigest.getInstance("SHA-256");
        // digest of zero‑length input
        String expectedHash2 = toHex(md2.digest());

        try (FileChannel ch = FileChannel.open(emptyPath, StandardOpenOption.READ)) {
            String actualHash2 = EncryptionUtilities.calculateFileHash(ch, MessageDigest.getInstance("SHA-256")).toLowerCase();
            assertEquals("Hash of empty file should match", expectedHash2, actualHash2);
        }

        // Clean up temporary files
        Files.deleteIfExists(nonEmptyPath);
        Files.deleteIfExists(emptyPath);
    }

    // Helper to convert a byte array to a lower‑case hex string (the format used by EncryptionUtilities)
    private static String toHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(Character.forDigit((b >> 4) & 0xF, 16));
            sb.append(Character.forDigit(b & 0xF, 16));
        }
        return sb.toString();
    }
}
