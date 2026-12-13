package com.cedarsoftware.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class EncryptionUtilities_fastSHA512_4_SDUTest {

    @Test
    public void testFastSHA512() throws IOException, NoSuchAlgorithmException {
        // ---------- Part 1: verify correct hash for a known file ----------
        // Create a temporary file with deterministic content
        File tempFile = File.createTempFile("sha512-test", ".txt");
        tempFile.deleteOnExit();
        String content = "The quick brown fox jumps over the lazy dog";
        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write(content);
        }

        // Compute expected SHA‑512 using the JDK MessageDigest
        MessageDigest md = MessageDigest.getInstance("SHA-512");
        byte[] fileBytes = Files.readAllBytes(tempFile.toPath());
        byte[] digest = md.digest(fileBytes);
        StringBuilder sb = new StringBuilder(digest.length * 2);
        for (byte b : digest) {
            sb.append(String.format("%02x", b));
        }
        String expectedHash = sb.toString(); // lower‑case hex

        // Call the method under test
        String actualHash = EncryptionUtilities.fastSHA512(tempFile);

        // Normalize case before comparison (EncryptionUtilities may return upper‑case hex)
        assertEquals("SHA‑512 hash should match the JDK implementation",
                     expectedHash,
                     actualHash != null ? actualHash.toLowerCase() : null);

        // ---------- Part 2: verify null is returned for an unreadable/non‑existent file ----------
        File missingFile = new File(tempFile.getParentFile(),
                                    "nonexistent-" + System.nanoTime());
        // Ensure the file truly does not exist
        assertFalse("Test setup failure: file should not exist", missingFile.exists());

        String missingHash = EncryptionUtilities.fastSHA512(missingFile);
        assertNull("fastSHA512 should return null when the file cannot be read", missingHash);
    }
}
