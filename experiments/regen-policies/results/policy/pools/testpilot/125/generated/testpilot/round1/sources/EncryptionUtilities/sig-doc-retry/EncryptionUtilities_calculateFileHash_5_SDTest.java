package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.file.Files;
import java.nio.file.StandardOpenOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class EncryptionUtilities_calculateFileHash_5_SDTest {

    @Test
    public void testCalculateFileHash() throws IOException, NoSuchAlgorithmException {
        // Prepare test data
        byte[] data = "The quick brown fox jumps over the lazy dog".getBytes("UTF-8");
        File tempFile = Files.createTempFile("hashTest", ".tmp").toFile();
        try (FileOutputStream fos = new FileOutputStream(tempFile)) {
            fos.write(data);
        }

        // Compute expected hash using the same MessageDigest directly
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        byte[] expectedBytes = md.digest(data);
        String expectedHex = bytesToHex(expectedBytes);

        // Compute hash via the method under test using a readable channel
        String actualHex;
        try (FileChannel channel = FileChannel.open(tempFile.toPath(), StandardOpenOption.READ)) {
            // Reset digest for fresh use
            MessageDigest digestForMethod = MessageDigest.getInstance("SHA-256");
            actualHex = EncryptionUtilities.calculateFileHash(channel, digestForMethod);
        }

        // Verify the result matches the expected hash
        assertEquals("Hash calculated by EncryptionUtilities does not match expected value",
                     expectedHex, actualHex);
    }

    // Helper to convert a byte array to a hex string (lower‑case)
    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(Character.forDigit((b >> 4) & 0xF, 16));
            sb.append(Character.forDigit(b & 0xF, 16));
        }
        return sb.toString();
    }
}
