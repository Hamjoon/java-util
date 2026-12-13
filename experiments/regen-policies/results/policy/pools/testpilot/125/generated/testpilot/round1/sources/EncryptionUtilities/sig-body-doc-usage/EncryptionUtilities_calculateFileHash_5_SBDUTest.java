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

public class EncryptionUtilities_calculateFileHash_5_SBDUTest {

    @Test
    public void testCalculateFileHash() throws IOException, NoSuchAlgorithmException {
        // ----- Prepare test data -------------------------------------------------
        // 1. Non‑empty file
        String text = "The quick brown fox jumps over the lazy dog";
        byte[] data = text.getBytes("UTF-8");
        Path tempFile = Files.createTempFile("hashTest", ".txt");
        Files.write(tempFile, data);

        // 2. Empty file
        Path emptyFile = Files.createTempFile("hashEmpty", ".txt");
        Files.write(emptyFile, new byte[0]);

        // ----- Expected hashes ---------------------------------------------------
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        md.update(data);
        String expectedNonEmpty = ByteUtilities.encode(md.digest());

        MessageDigest mdEmpty = MessageDigest.getInstance("SHA-256");
        mdEmpty.update(new byte[0]);
        String expectedEmpty = ByteUtilities.encode(mdEmpty.digest());

        // ----- Exercise calculateFileHash ----------------------------------------
        // Non‑empty file
        try (FileChannel channel = FileChannel.open(tempFile, StandardOpenOption.READ)) {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            String actual = EncryptionUtilities.calculateFileHash(channel, digest);
            assertEquals("Hash of non‑empty file should match expected value", expectedNonEmpty, actual);
        }

        // Empty file
        try (FileChannel channel = FileChannel.open(emptyFile, StandardOpenOption.READ)) {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            String actual = EncryptionUtilities.calculateFileHash(channel, digest);
            assertEquals("Hash of empty file should match expected value", expectedEmpty, actual);
        }

        // Clean up temporary files
        Files.deleteIfExists(tempFile);
        Files.deleteIfExists(emptyFile);
    }
}
