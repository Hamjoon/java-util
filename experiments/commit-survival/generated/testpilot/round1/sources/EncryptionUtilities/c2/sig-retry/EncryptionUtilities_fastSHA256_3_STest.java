package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Tests for {@link EncryptionUtilities#fastSHA256(File)}.
 */
public class EncryptionUtilities_fastSHA256_3_STest {

    @Test
    public void testFastSHA256() throws IOException, NoSuchAlgorithmException {
        // Arrange – create a temporary file with known content
        File tempFile = File.createTempFile("fastSHA256Test", ".txt");
        tempFile.deleteOnExit();
        String content = "Hello World";
        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write(content);
        }

        // Compute the expected SHA‑256 hash using the JDK directly
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        byte[] expectedBytes = md.digest(content.getBytes(StandardCharsets.UTF_8));
        String expectedHash = bytesToHex(expectedBytes); // lower‑case hex

        // Act – invoke the method under test
        String actualHash = EncryptionUtilities.fastSHA256(tempFile);
        // The implementation returns upper‑case hex; normalise to lower‑case for comparison
        actualHash = actualHash.toLowerCase();

        // Assert – the hashes must match
        assertEquals("SHA‑256 hash of the file does not match the expected value",
                     expectedHash, actualHash);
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
