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

import static org.junit.Assert.assertEquals;

public class EncryptionUtilities_calculateFileHash_5_SBUTest {

    @Test
    public void testCalculateFileHash() throws IOException, NoSuchAlgorithmException {
        // ----- 1. Test with a non‑empty file -----
        byte[] data = "The quick brown fox jumps over the lazy dog".getBytes("UTF-8");
        Path tempFile = Files.createTempFile("hashTest", ".txt");
        Files.write(tempFile, data);

        // Expected hash using a plain MessageDigest
        MessageDigest mdPlain = MessageDigest.getInstance("SHA-256");
        mdPlain.update(data);
        String expectedHash = ByteUtilities.encode(mdPlain.digest());

        // Hash produced by the method under test
        try (FileChannel channel = FileChannel.open(tempFile, StandardOpenOption.READ)) {
            MessageDigest mdForMethod = MessageDigest.getInstance("SHA-256");
            String actualHash = EncryptionUtilities.calculateFileHash(channel, mdForMethod);
            assertEquals("Hash of non‑empty file should match expected SHA‑256 value", expectedHash, actualHash);
        }

        // ----- 2. Test with an empty file (edge case) -----
        Path emptyFile = Files.createTempFile("hashEmpty", ".txt");
        // No data written – file is empty

        // Expected hash of an empty byte array
        MessageDigest mdEmptyPlain = MessageDigest.getInstance("SHA-256");
        mdEmptyPlain.update(new byte[0]);
        String expectedEmptyHash = ByteUtilities.encode(mdEmptyPlain.digest());

        try (FileChannel emptyChannel = FileChannel.open(emptyFile, StandardOpenOption.READ)) {
            MessageDigest mdEmptyForMethod = MessageDigest.getInstance("SHA-256");
            String actualEmptyHash = EncryptionUtilities.calculateFileHash(emptyChannel, mdEmptyForMethod);
            assertEquals("Hash of empty file should match expected SHA‑256 value", expectedEmptyHash, actualEmptyHash);
        }

        // Cleanup temporary files
        Files.deleteIfExists(tempFile);
        Files.deleteIfExists(emptyFile);
    }
}
