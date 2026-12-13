package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class EncryptionUtilities_fastSHA256_3_SBTest {

    @Test
    public void testFastSHA256() throws IOException, NoSuchAlgorithmException {
        // ----- Part 1: Verify correct hash for an existing file -----
        // Create a temporary file with known content
        File tempFile = Files.createTempFile("sha256-test", ".txt").toFile();
        try {
            byte[] content = "Hello World".getBytes(StandardCharsets.UTF_8);
            Files.write(tempFile.toPath(), content);

            // Compute expected SHA‑256 hash using JDK MessageDigest
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] expectedBytes = md.digest(content);
            StringBuilder sb = new StringBuilder(expectedBytes.length * 2);
            for (byte b : expectedBytes) {
                sb.append(String.format("%02x", b));
            }
            String expectedHash = sb.toString();

            // Call the method under test
            String actualHash = EncryptionUtilities.fastSHA256(tempFile);

            // Verify the hash matches
            assertEquals("SHA‑256 hash should match the expected value", expectedHash, actualHash);
        } finally {
            // Ensure the temporary file is removed
            tempFile.delete();
        }

        // ----- Part 2: Verify null is returned for a non‑existent file -----
        // The file has been deleted above; calling the method should return null
        String missingHash = EncryptionUtilities.fastSHA256(tempFile);
        assertNull("fastSHA256 should return null for a missing file", missingHash);
    }
}
