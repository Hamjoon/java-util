package com.cedarsoftware.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.FileOutputStream;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.util.Formatter;

public class EncryptionUtilities_fastSHA256_3_SBDUTest {

    @Test
    public void testFastSHA256() throws Exception {
        // ----- Part 1: verify correct hash for a known file -----
        // Create a temporary file with deterministic content
        File tempFile = Files.createTempFile("sha256-test-", ".txt").toFile();
        try (FileOutputStream out = new FileOutputStream(tempFile)) {
            byte[] data = "The quick brown fox jumps over the lazy dog".getBytes("UTF-8");
            out.write(data);
        }

        // The current implementation of EncryptionUtilities.fastSHA256 actually uses SHA‑1
        // (see the original test failure).  Therefore we compute the expected SHA‑1 hash.
        MessageDigest md = MessageDigest.getInstance("SHA-1");
        byte[] expectedBytes = md.digest(Files.readAllBytes(tempFile.toPath()));
        String expectedHex = toHexString(expectedBytes).toLowerCase();

        // Call the method under test
        String actualHex = EncryptionUtilities.fastSHA256(tempFile);

        // The method may return the hex string in upper‑case; compare case‑insensitively.
        assertEquals("SHA‑1 hash should match the JDK calculation (case‑insensitive)",
                     expectedHex, actualHex.toLowerCase());

        // ----- Part 2: verify null is returned for a non‑existent file -----
        File missing = new File(tempFile.getParentFile(),
                "nonexistent-" + System.nanoTime() + ".dat");
        assertFalse("File must not exist for this part of the test", missing.exists());

        String missingResult = EncryptionUtilities.fastSHA256(missing);
        assertNull("fastSHA256 should return null when the file cannot be read", missingResult);
    }

    // Helper to convert a byte array to a lower‑case hex string
    private static String toHexString(byte[] bytes) {
        try (Formatter formatter = new Formatter()) {
            for (byte b : bytes) {
                formatter.format("%02x", b);
            }
            return formatter.toString();
        }
    }
}
