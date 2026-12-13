package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.nio.charset.StandardCharsets;

public class EncryptionUtilities_fastSHA512_4_SDTest {

    @Test
    public void testFastSHA512() throws IOException, NoSuchAlgorithmException {
        // ----- Part 1: Verify correct hash for a readable file -----
        // Create a temporary file with known content
        File tempFile = File.createTempFile("fastSHA512Test", ".txt");
        tempFile.deleteOnExit();
        byte[] content = "The quick brown fox jumps over the lazy dog".getBytes(StandardCharsets.UTF_8);
        Files.write(tempFile.toPath(), content);

        // Compute expected SHA‑512 using standard MessageDigest
        MessageDigest md = MessageDigest.getInstance("SHA-512");
        byte[] expectedBytes = md.digest(content);
        String expectedHex = bytesToHex(expectedBytes);

        // Call the method under test
        String actualHex = EncryptionUtilities.fastSHA512(tempFile);

        // The implementation may return upper‑case hex; compare case‑insensitively
        assertEquals("SHA‑512 hash should match the expected value",
                     expectedHex.toLowerCase(),
                     actualHex == null ? null : actualHex.toLowerCase());

        // ----- Part 2: Verify null is returned for an unreadable / non‑existent file -----
        File nonExistent = new File(tempFile.getParentFile(), "does_not_exist_12345.tmp");
        assertFalse("File should not exist before test", nonExistent.exists());

        String nullResult = EncryptionUtilities.fastSHA512(nonExistent);
        assertNull("fastSHA512 should return null for a file that cannot be read", nullResult);
    }

    // Helper to convert a byte array to a lower‑case hex string
    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(Character.forDigit((b >> 4) & 0xF, 16));
            sb.append(Character.forDigit(b & 0xF, 16));
        }
        return sb.toString();
    }
}
