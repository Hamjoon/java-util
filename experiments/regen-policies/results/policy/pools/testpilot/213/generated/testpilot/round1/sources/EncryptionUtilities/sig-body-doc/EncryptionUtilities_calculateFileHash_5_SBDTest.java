package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Tests for {@link EncryptionUtilities#calculateFileHash(java.nio.channels.FileChannel, java.security.MessageDigest)}.
 */
public class EncryptionUtilities_calculateFileHash_5_SBDTest {

    @Test
    public void testCalculateFileHash() throws IOException, NoSuchAlgorithmException {
        // ----- Arrange -------------------------------------------------------
        // Create a temporary file with deterministic content.
        File tempFile = File.createTempFile("hashTest", ".bin");
        tempFile.deleteOnExit();

        byte[] content = new byte[1024];
        for (int i = 0; i < content.length; i++) {
            content[i] = (byte) (i % 256);
        }

        try (FileOutputStream fos = new FileOutputStream(tempFile)) {
            fos.write(content);
        }

        // Compute the expected hash directly using MessageDigest.
        MessageDigest mdExpected = MessageDigest.getInstance("SHA-256");
        mdExpected.update(content);
        String expectedHex = bytesToHex(mdExpected.digest());

        // Open a FileChannel for the file.
        try (FileChannel channel = FileChannel.open(tempFile.toPath())) {
            // ----- Act ---------------------------------------------------------
            MessageDigest mdUnderTest = MessageDigest.getInstance("SHA-256");
            String actualHex = EncryptionUtilities.calculateFileHash(channel, mdUnderTest);

            // ----- Assert ------------------------------------------------------
            assertEquals("Hash calculated by EncryptionUtilities should match the direct digest",
                    expectedHex.toLowerCase(), actualHex.toLowerCase());
        }
    }

    // ------------------------------------------------------------------------
    // Helper to convert a byte array to a lower‑case hexadecimal string.
    // ------------------------------------------------------------------------
    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(Character.forDigit((b >> 4) & 0xF, 16));
            sb.append(Character.forDigit(b & 0xF, 16));
        }
        return sb.toString();
    }
}
