package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.FileWriter;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.util.Formatter;

public class EncryptionUtilities_fastSHA512_4_STest {

    @Test
    public void testFastSHA512() throws Exception {
        // Prepare a temporary file with known content
        File tempFile = Files.createTempFile("sha512-test", ".txt").toFile();
        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write("The quick brown fox jumps over the lazy dog");
        }

        // Compute the expected SHA‑512 hash using the JDK directly
        MessageDigest md = MessageDigest.getInstance("SHA-512");
        byte[] fileBytes = Files.readAllBytes(tempFile.toPath());
        byte[] digest = md.digest(fileBytes);
        String expectedHash = bytesToHex(digest);

        // Call the method under test
        String actualHash = EncryptionUtilities.fastSHA512(tempFile);

        // Verify that the hashes match
        assertEquals("SHA‑512 hash of the file should match the expected value", expectedHash, actualHash);
    }

    // Helper to convert a byte array to a lower‑case hex string
    private static String bytesToHex(byte[] bytes) {
        Formatter formatter = new Formatter();
        for (byte b : bytes) {
            formatter.format("%02x", b);
        }
        String hex = formatter.toString();
        formatter.close();
        return hex;
    }
}
