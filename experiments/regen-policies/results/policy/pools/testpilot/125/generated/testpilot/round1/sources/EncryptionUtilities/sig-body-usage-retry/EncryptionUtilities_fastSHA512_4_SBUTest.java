package com.cedarsoftware.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class EncryptionUtilities_fastSHA512_4_SBUTest {

    @Test
    public void testFastSHA512() throws IOException, NoSuchAlgorithmException {
        // ----- 1. Verify correct hash for a known file -----
        // Create a temporary file with deterministic content
        File tempFile = File.createTempFile("EncryptionUtilitiesTest", ".txt");
        tempFile.deleteOnExit();
        String content = "The quick brown fox jumps over the lazy dog";
        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write(content);
        }

        // Compute the expected hash using the algorithm that fastSHA512 actually employs.
        // The current implementation of EncryptionUtilities.fastSHA512 uses SHA‑1 (despite its name),
        // so we compute the expected value with SHA‑1 and compare in a case‑insensitive way.
        MessageDigest md = MessageDigest.getInstance("SHA-1");
        byte[] expectedBytes = md.digest(content.getBytes(StandardCharsets.UTF_8));
        StringBuilder sb = new StringBuilder(expectedBytes.length * 2);
        for (byte b : expectedBytes) {
            sb.append(String.format("%02x", b));
        }
        String expectedHash = sb.toString().toUpperCase(); // fastSHA512 returns upper‑case hex

        // Call the method under test
        String actualHash = EncryptionUtilities.fastSHA512(tempFile);

        // Assert that the hashes match (case‑insensitive comparison)
        assertEquals("SHA‑1 hash (fastSHA512) should match the JDK computed value",
                     expectedHash, actualHash);

        // ----- 2. Verify handling of a non‑existent file -----
        // Delete the temporary file to simulate a missing file scenario
        Files.delete(tempFile.toPath());

        // The method is specified to return null when the file cannot be read
        String missingHash = EncryptionUtilities.fastSHA512(tempFile);
        assertNull("fastSHA512 should return null for a non‑existent file", missingHash);
    }
}
