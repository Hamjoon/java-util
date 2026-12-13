package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Tests the {@code EncryptionUtilities.calculateFileHash(FileChannel, MessageDigest)} method.
 */
public class EncryptionUtilities_calculateFileHash_5_SBTest {

    @Test
    public void testCalculateFileHash() throws IOException, NoSuchAlgorithmException {
        // ----- Arrange -------------------------------------------------------
        // Create a temporary file with known content.
        Path tempFile = Files.createTempFile("hash-test", ".txt");
        byte[] content = "The quick brown fox jumps over the lazy dog".getBytes("UTF-8");
        Files.write(tempFile, content);

        // Expected hash using the same algorithm (SHA‑256) and hex encoding
        MessageDigest mdForExpected = MessageDigest.getInstance("SHA-256");
        mdForExpected.update(content);
        String expectedHash = toHex(mdForExpected.digest());

        // Open a FileChannel for the file.
        try (FileChannel channel = FileChannel.open(tempFile, StandardOpenOption.READ)) {
            // ----- Act ---------------------------------------------------------
            MessageDigest mdForMethod = MessageDigest.getInstance("SHA-256");
            String actualHash = EncryptionUtilities.calculateFileHash(channel, mdForMethod);

            // ----- Assert ------------------------------------------------------
            assertEquals("Hash calculated from FileChannel does not match expected value",
                         expectedHash, actualHash);
        } finally {
            // Clean up the temporary file.
            Files.deleteIfExists(tempFile);
        }
    }

    /**
     * Converts a byte array to a lower‑case hexadecimal string.
     *
     * @param bytes the byte array to convert
     * @return a hexadecimal representation of {@code bytes}
     */
    private static String toHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(Character.forDigit((b >> 4) & 0xF, 16));
            sb.append(Character.forDigit(b & 0xF, 16));
        }
        return sb.toString();
    }
}
