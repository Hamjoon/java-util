package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import com.cedarsoftware.util.ByteUtilities;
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

public class EncryptionUtilities_calculateFileHash_5_SBUTest {

    @Test
    public void testCalculateFileHash() throws IOException, NoSuchAlgorithmException {
        // Prepare two temporary files: one with data, one empty
        Path dataFile = Files.createTempFile("hashTestData", ".bin");
        Path emptyFile = Files.createTempFile("hashTestEmpty", ".bin");

        try {
            // Write known content to the data file
            byte[] content = "The quick brown fox jumps over the lazy dog".getBytes("UTF-8");
            Files.write(dataFile, content);

            // ---------- Test non‑empty file ----------
            // Expected hash using a plain MessageDigest
            MessageDigest mdExpected = MessageDigest.getInstance("SHA-256");
            mdExpected.update(content);
            String expectedHash = ByteUtilities.encode(mdExpected.digest());

            // Compute hash via the method under test
            try (FileChannel channel = FileChannel.open(dataFile, StandardOpenOption.READ)) {
                MessageDigest mdActual = MessageDigest.getInstance("SHA-256");
                String actualHash = EncryptionUtilities.calculateFileHash(channel, mdActual);
                assertEquals("Hash of non‑empty file should match expected SHA‑256 value", expectedHash, actualHash);
            }

            // ---------- Test empty file ----------
            // Expected hash for an empty file (SHA‑256 of zero bytes)
            MessageDigest mdEmptyExpected = MessageDigest.getInstance("SHA-256");
            String expectedEmptyHash = ByteUtilities.encode(mdEmptyExpected.digest());

            try (FileChannel emptyChannel = FileChannel.open(emptyFile, StandardOpenOption.READ)) {
                MessageDigest mdEmptyActual = MessageDigest.getInstance("SHA-256");
                String actualEmptyHash = EncryptionUtilities.calculateFileHash(emptyChannel, mdEmptyActual);
                assertEquals("Hash of empty file should match SHA‑256 of zero bytes", expectedEmptyHash, actualEmptyHash);
            }
        } finally {
            // Clean up temporary files
            Files.deleteIfExists(dataFile);
            Files.deleteIfExists(emptyFile);
        }
    }
}
