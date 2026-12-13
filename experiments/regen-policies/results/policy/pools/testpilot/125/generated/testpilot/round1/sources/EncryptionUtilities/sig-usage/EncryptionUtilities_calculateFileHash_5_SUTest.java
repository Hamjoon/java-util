package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Tests the {@code EncryptionUtilities.calculateFileHash(FileChannel, MessageDigest)} method.
 */
public class EncryptionUtilities_calculateFileHash_5_SUTest {

    @Test
    public void testCalculateFileHash() throws IOException, NoSuchAlgorithmException {
        // Arrange – create a temporary file with known content
        Path tempFile = Files.createTempFile("hash-test", ".txt");
        byte[] data = "The quick brown fox jumps over the lazy dog".getBytes("UTF-8");
        Files.write(tempFile, data);

        // Expected hash – compute directly using MessageDigest
        MessageDigest mdExpected = MessageDigest.getInstance("SHA-256");
        mdExpected.update(data);
        String expectedHex = bytesToHex(mdExpected.digest());

        // Act – use the SUT method
        try (FileChannel channel = FileChannel.open(tempFile, StandardOpenOption.READ)) {
            MessageDigest mdActual = MessageDigest.getInstance("SHA-256");
            String actualHex = EncryptionUtilities.calculateFileHash(channel, mdActual);
            // Assert – the two hex strings must be identical (case‑insensitive)
            assertEquals("SHA‑256 hash computed by EncryptionUtilities does not match expected value",
                         expectedHex.toLowerCase(),
                         actualHex.toLowerCase());
        } finally {
            // Cleanup
            Files.deleteIfExists(tempFile);
        }
    }

    /** Simple utility to convert a byte array to a hex string. */
    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(Character.forDigit((b >> 4) & 0xF, 16));
            sb.append(Character.forDigit(b & 0xF, 16));
        }
        return sb.toString();
    }
}
