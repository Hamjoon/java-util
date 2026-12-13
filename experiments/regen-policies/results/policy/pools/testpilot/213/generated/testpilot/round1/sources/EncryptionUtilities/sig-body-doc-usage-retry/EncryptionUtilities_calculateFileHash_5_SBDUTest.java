package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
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
import java.util.Random;

public class EncryptionUtilities_calculateFileHash_5_SBDUTest {

    @Test
    public void testCalculateFileHash() throws IOException, NoSuchAlgorithmException {
        // ----- Prepare test data -------------------------------------------------
        // Small content (fits in buffer)
        byte[] smallContent = "Hello World".getBytes("UTF-8");

        // Larger content (exceeds the 64 KB buffer used by the method)
        byte[] largeContent = new byte[200 * 1024]; // 200 KB
        new Random(0xDEADBEEF).nextBytes(largeContent);

        // Combine both into one file to test both paths in a single run
        byte[] combined = new byte[smallContent.length + largeContent.length];
        System.arraycopy(smallContent, 0, combined, 0, smallContent.length);
        System.arraycopy(largeContent, 0, combined, smallContent.length, largeContent.length);

        Path tempFile = Files.createTempFile("encUtilTest", ".bin");
        try {
            Files.write(tempFile, combined);

            // ----- Expected hash -------------------------------------------------
            MessageDigest mdExpected = MessageDigest.getInstance("SHA-256");
            mdExpected.update(combined);
            String expectedHex = bytesToHex(mdExpected.digest());

            // ----- Invoke the method under test ----------------------------------
            try (FileChannel channel = FileChannel.open(tempFile, StandardOpenOption.READ)) {
                MessageDigest mdActual = MessageDigest.getInstance("SHA-256");
                // EncryptionUtilities returns an upper‑case hex string; normalise to lower‑case
                String actualHex = EncryptionUtilities.calculateFileHash(channel, mdActual).toLowerCase();
                assertEquals("Hash calculated by calculateFileHash should match manual digest",
                             expectedHex, actualHex);
            }
        } finally {
            Files.deleteIfExists(tempFile);
        }
    }

    // Helper to convert a byte array to a lower‑case hex string (matches ByteUtilities.encode output)
    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(Character.forDigit((b >> 4) & 0xF, 16));
            sb.append(Character.forDigit(b & 0xF, 16));
        }
        return sb.toString();
    }
}
