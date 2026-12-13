package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/**
 * Tests for {@link EncryptionUtilities#fastSHA1(File)}.
 */
public class EncryptionUtilities_fastSHA1_2_STest {

    @Test
    public void testFastSHA1() throws Exception {
        // Arrange: create a temporary file with known content
        Path tempPath = Files.createTempFile("fastSHA1Test", ".txt");
        byte[] content = "Hello World".getBytes(StandardCharsets.UTF_8);
        Files.write(tempPath, content);
        File tempFile = tempPath.toFile();

        // Compute the expected SHA‑1 hash using the JDK directly.
        // EncryptionUtilities.fastSHA1 returns the hash in UPPER‑CASE hex,
        // so we convert the expected value to upper case as well.
        MessageDigest md = MessageDigest.getInstance("SHA-1");
        String expectedHash = toHexString(md.digest(content)).toUpperCase();

        // Act: invoke the method under test
        String actualHash = EncryptionUtilities.fastSHA1(tempFile);

        // Assert: the hashes must match
        assertEquals("SHA‑1 hash of the file does not match the expected value",
                     expectedHash, actualHash);

        // Clean up
        Files.deleteIfExists(tempPath);
    }

    // Helper to convert a byte array to a lower‑case hex string (the format used by fastSHA1 before case conversion)
    private static String toHexString(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(Character.forDigit((b >> 4) & 0xF, 16));
            sb.append(Character.forDigit(b & 0xF, 16));
        }
        return sb.toString();
    }
}
