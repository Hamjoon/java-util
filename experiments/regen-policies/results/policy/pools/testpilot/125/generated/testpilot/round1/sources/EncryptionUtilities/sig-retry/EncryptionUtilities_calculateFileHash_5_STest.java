package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.file.StandardOpenOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class EncryptionUtilities_calculateFileHash_5_STest {

    @Test
    public void testCalculateFileHash() throws IOException, NoSuchAlgorithmException {
        // Prepare test data
        byte[] data = "The quick brown fox jumps over the lazy dog".getBytes("UTF-8");

        // Create a temporary file and write the data
        File tempFile = File.createTempFile("hashTest", ".tmp");
        tempFile.deleteOnExit();
        try (FileOutputStream fos = new FileOutputStream(tempFile)) {
            fos.write(data);
        }

        // Compute the expected hash using a fresh MessageDigest
        MessageDigest mdExpected = MessageDigest.getInstance("SHA-256");
        byte[] expectedBytes = mdExpected.digest(data);
        String expectedHex = bytesToHex(expectedBytes);

        // Open a FileChannel for the same file
        try (FileChannel channel = FileChannel.open(tempFile.toPath(), StandardOpenOption.READ)) {
            // Use a new MessageDigest instance for the method under test
            MessageDigest mdForMethod = MessageDigest.getInstance("SHA-256");
            String actualHex = EncryptionUtilities.calculateFileHash(channel, mdForMethod);
            // The implementation returns upper‑case hex; normalise to lower‑case for comparison
            actualHex = actualHex.toLowerCase();
            assertEquals("Hash calculated by EncryptionUtilities does not match expected value",
                         expectedHex, actualHex);
        }
    }

    // Helper to convert a byte array to a lower‑case hex string (matches typical implementations)
    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(Character.forDigit((b >> 4) & 0xF, 16));
            sb.append(Character.forDigit(b & 0xF, 16));
        }
        return sb.toString();
    }
}
