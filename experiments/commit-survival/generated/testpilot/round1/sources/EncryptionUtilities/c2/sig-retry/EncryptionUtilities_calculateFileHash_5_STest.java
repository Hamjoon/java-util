package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.channels.FileChannel;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Tests for {@link EncryptionUtilities#calculateFileHash(java.nio.channels.FileChannel, java.security.MessageDigest)}.
 */
public class EncryptionUtilities_calculateFileHash_5_STest {

    @Test
    public void testCalculateFileHash() throws IOException, NoSuchAlgorithmException {
        // Prepare test data
        byte[] data = "Hello World".getBytes("UTF-8");
        File tempFile = File.createTempFile("hashTest", ".tmp");
        tempFile.deleteOnExit();

        // Write data to the temporary file
        try (FileOutputStream fos = new FileOutputStream(tempFile)) {
            fos.write(data);
        }

        // Compute expected hash directly (lower‑case hex)
        MessageDigest mdDirect = MessageDigest.getInstance("SHA-256");
        byte[] expectedBytes = mdDirect.digest(data);
        StringBuilder sb = new StringBuilder();
        for (byte b : expectedBytes) {
            sb.append(String.format("%02x", b));
        }
        String expectedHex = sb.toString();

        // Compute hash using the method under test
        MessageDigest mdForMethod = MessageDigest.getInstance("SHA-256");
        String actualHex;
        try (FileChannel channel = new java.io.FileInputStream(tempFile).getChannel()) {
            actualHex = EncryptionUtilities.calculateFileHash(channel, mdForMethod);
        }

        // Normalize case (the utility returns upper‑case hex)
        actualHex = actualHex.toLowerCase();

        // Verify that the hashes match
        assertEquals(
                "Hash calculated by EncryptionUtilities should match direct MessageDigest result",
                expectedHex,
                actualHex
        );
    }
}
