package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.FileWriter;
import java.nio.file.Files;
import java.security.MessageDigest;

public class EncryptionUtilities_fastMD5_1_STest {

    @Test
    public void testFastMD5() throws Exception {
        // Arrange: create a temporary file with known content
        File tempFile = File.createTempFile("md5test", ".txt");
        tempFile.deleteOnExit();
        String content = "The quick brown fox jumps over the lazy dog";
        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write(content);
        }

        // Compute the expected MD5 using the standard MessageDigest API
        MessageDigest md = MessageDigest.getInstance("MD5");
        byte[] digest = md.digest(content.getBytes("UTF-8"));
        String expected = bytesToHex(digest).toLowerCase();

        // Act: invoke the method under test
        String actual = EncryptionUtilities.fastMD5(tempFile);

        // Assert: the fastMD5 result should match the expected MD5 string (case‑insensitive)
        assertNotNull("fastMD5 should not return null for an existing file", actual);
        assertEquals("MD5 hash does not match expected value", expected, actual.toLowerCase());
    }

    // Helper to convert a byte array to a hex string
    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(Character.forDigit((b >> 4) & 0xF, 16));
            sb.append(Character.forDigit(b & 0xF, 16));
        }
        return sb.toString();
    }
}
