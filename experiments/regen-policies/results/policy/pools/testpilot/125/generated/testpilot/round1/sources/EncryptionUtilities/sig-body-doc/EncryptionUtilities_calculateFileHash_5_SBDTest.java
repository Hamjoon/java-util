package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Random;

import static org.junit.Assert.assertEquals;

public class EncryptionUtilities_calculateFileHash_5_SBDTest {

    @Test
    public void testCalculateFileHash() throws IOException, NoSuchAlgorithmException {
        // Create a temporary file larger than the internal 64 KB buffer to force multiple reads
        Path tempFile = Files.createTempFile("hashTest", ".bin");
        try {
            // Fill the file with deterministic random data (100 KB)
            byte[] data = new byte[100 * 1024];
            new Random(0xDEADBEEF).nextBytes(data);
            Files.write(tempFile, data);

            // Compute the expected SHA‑256 hash using the standard API
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update(data);
            String expectedHex = toHex(md.digest());

            // Use the method under test
            try (FileChannel channel = FileChannel.open(tempFile, StandardOpenOption.READ)) {
                String actualHex = EncryptionUtilities.calculateFileHash(channel,
                        MessageDigest.getInstance("SHA-256"));
                // The utility returns lower‑case hex; normalise both sides for safety
                assertEquals(expectedHex.toLowerCase(), actualHex.toLowerCase());
            }
        } finally {
            // Clean up the temporary file
            Files.deleteIfExists(tempFile);
        }
    }

    /** Simple hex encoder – produces lower‑case output, matching ByteUtilities.encode. */
    private static String toHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(Character.forDigit((b >> 4) & 0xF, 16));
            sb.append(Character.forDigit(b & 0xF, 16));
        }
        return sb.toString();
    }
}
