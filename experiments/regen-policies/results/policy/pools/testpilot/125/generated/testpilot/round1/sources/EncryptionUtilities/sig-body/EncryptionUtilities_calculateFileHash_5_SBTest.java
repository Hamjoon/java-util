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

public class EncryptionUtilities_calculateFileHash_5_SBTest {

    @Test
    public void testCalculateFileHash() throws IOException, NoSuchAlgorithmException {
        // Create a temporary file larger than the internal buffer (64KB) to exercise the loop.
        Path tempFile = Files.createTempFile("hashTest", ".bin");
        try {
            // Fill the file with a deterministic pattern (0,1,2,...)
            int size = 200 * 1024; // 200 KB
            byte[] data = new byte[size];
            for (int i = 0; i < size; i++) {
                data[i] = (byte) (i & 0xFF);
            }
            Files.write(tempFile, data);

            // Compute the expected hash using a fresh MessageDigest.
            MessageDigest mdExpected = MessageDigest.getInstance("SHA-256");
            mdExpected.update(data);
            String expectedHash = ByteUtilities.encode(mdExpected.digest());

            // Open a FileChannel to the temporary file.
            try (FileChannel channel = FileChannel.open(tempFile, StandardOpenOption.READ)) {
                // Use a new MessageDigest instance for the method under test.
                MessageDigest mdActual = MessageDigest.getInstance("SHA-256");
                String actualHash = EncryptionUtilities.calculateFileHash(channel, mdActual);
                assertEquals("Hash computed by calculateFileHash should match the direct digest", expectedHash, actualHash);
            }
        } finally {
            // Clean up the temporary file.
            Files.deleteIfExists(tempFile);
        }
    }
}
