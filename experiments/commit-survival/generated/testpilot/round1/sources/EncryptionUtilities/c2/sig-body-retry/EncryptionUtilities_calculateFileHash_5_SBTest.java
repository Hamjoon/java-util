package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.channels.FileChannel;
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
        File tempFile = File.createTempFile("hashTest", ".tmp");
        tempFile.deleteOnExit();
        byte[] data = "The quick brown fox jumps over the lazy dog".getBytes("UTF-8");
        try (FileOutputStream fos = new FileOutputStream(tempFile)) {
            fos.write(data);
        }

        // Compute the expected hash using a fresh MessageDigest instance.
        MessageDigest mdExpected = MessageDigest.getInstance("SHA-256");
        mdExpected.update(data);
        String expectedHash = toHex(mdExpected.digest());

        // Open a **readable** FileChannel for the file.
        try (FileChannel channel = new FileInputStream(tempFile).getChannel()) {
            // ----- Act ---------------------------------------------------------
            MessageDigest mdActual = MessageDigest.getInstance("SHA-256");
            String actualHash = EncryptionUtilities.calculateFileHash(channel, mdActual);

            // ----- Assert ------------------------------------------------------
            assertEquals("Hash calculated by EncryptionUtilities does not match expected value",
                    expectedHash, actualHash);
        }
    }

    /**
     * Helper that converts a byte array to a lower‑case hexadecimal string.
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
