package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import com.cedarsoftware.util.ByteUtilities;
import org.junit.Test;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

import static org.junit.Assert.*;

public class EncryptionUtilities_calculateFileHash_5_SBTest {

    @Test
    public void testCalculateFileHash() throws IOException, NoSuchAlgorithmException {
        // Arrange – create a temporary file with known content
        Path tempFile = Files.createTempFile("hashTest", ".txt");
        byte[] data = "The quick brown fox jumps over the lazy dog".getBytes("UTF-8");
        Files.write(tempFile, data);

        // Compute the expected hash using the same algorithm (SHA-256) directly
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        md.update(data);
        String expectedHash = ByteUtilities.encode(md.digest());

        // Act – open a FileChannel and invoke the method under test
        try (FileChannel channel = FileChannel.open(tempFile, StandardOpenOption.READ)) {
            // Need a fresh MessageDigest instance because the previous one was already digested
            MessageDigest mdForMethod = MessageDigest.getInstance("SHA-256");
            String actualHash = EncryptionUtilities.calculateFileHash(channel, mdForMethod);

            // Assert – the calculated hash must match the expected one
            assertEquals("Hash calculated from FileChannel does not match expected hash", expectedHash, actualHash);
        } finally {
            // Clean up the temporary file
            Files.deleteIfExists(tempFile);
        }
    }
}
