package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Tests for {@link EncryptionUtilities#calculateFileHash(java.nio.channels.FileChannel, java.security.MessageDigest)}.
 */
public class EncryptionUtilities_calculateFileHash_5_SDUTest {

    @Test
    public void testCalculateFileHash() throws IOException, NoSuchAlgorithmException {
        // ----- Test with non‑empty content -----
        String content = "The quick brown fox jumps over the lazy dog";
        Path nonEmptyFile = Files.createTempFile("hashTest", ".txt");
        Files.write(nonEmptyFile, content.getBytes());

        // Expected hash using a plain MessageDigest (lower‑case hex)
        MessageDigest plainDigest = MessageDigest.getInstance("SHA-256");
        byte[] expectedBytes = plainDigest.digest(Files.readAllBytes(nonEmptyFile));
        String expectedHex = toHex(expectedBytes);

        // Actual hash using the utility method
        try (FileChannel channel = FileChannel.open(nonEmptyFile, StandardOpenOption.READ)) {
            MessageDigest utilDigest = MessageDigest.getInstance("SHA-256");
            String actualHex = EncryptionUtilities.calculateFileHash(channel, utilDigest);
            // EncryptionUtilities returns upper‑case hex; normalise to lower‑case for comparison
            assertEquals("Hash of non‑empty file should match expected SHA‑256 value",
                         expectedHex, actualHex.toLowerCase());
        }

        // ----- Test with empty file -----
        Path emptyFile = Files.createTempFile("hashEmptyTest", ".txt");
        // No content written – file is empty

        // Expected hash for empty input (SHA‑256 of zero‑length) – lower‑case hex
        MessageDigest emptyDigest = MessageDigest.getInstance("SHA-256");
        String expectedEmptyHex = toHex(emptyDigest.digest());

        try (FileChannel emptyChannel = FileChannel.open(emptyFile, StandardOpenOption.READ)) {
            MessageDigest utilEmptyDigest = MessageDigest.getInstance("SHA-256");
            String actualEmptyHex = EncryptionUtilities.calculateFileHash(emptyChannel, utilEmptyDigest);
            assertEquals("Hash of empty file should match expected SHA‑256 value",
                         expectedEmptyHex, actualEmptyHex.toLowerCase());
        }

        // Cleanup temporary files
        Files.deleteIfExists(nonEmptyFile);
        Files.deleteIfExists(emptyFile);
    }

    /** Helper to convert a byte array to a lower‑case hexadecimal string. */
    private static String toHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(Character.forDigit((b >> 4) & 0xF, 16));
            sb.append(Character.forDigit(b & 0xF, 16));
        }
        return sb.toString();
    }
}
