package com.cedarsoftware.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.*;
import java.nio.file.*;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class EncryptionUtilities_fastSHA1_2_SBTest {

    @Test
    public void testFastSHA1() throws IOException, NoSuchAlgorithmException {
        // ---------- Part 1: valid file ----------
        // Create a temporary file with known content
        Path tempPath = Files.createTempFile("sha1test", ".txt");
        File tempFile = tempPath.toFile();
        try {
            String content = "The quick brown fox jumps over the lazy dog";
            Files.write(tempPath, content.getBytes("UTF-8"));

            // Compute expected SHA‑1 using JDK MessageDigest
            MessageDigest md = MessageDigest.getInstance("SHA-1");
            byte[] expectedBytes = md.digest(content.getBytes("UTF-8"));
            String expectedHex = toHex(expectedBytes);

            // Call the method under test
            String actualHex = EncryptionUtilities.fastSHA1(tempFile);

            // Verify the hash matches (case‑insensitive comparison)
            assertEquals("SHA‑1 hash should match the expected value",
                         expectedHex,
                         actualHex != null ? actualHex.toLowerCase() : null);
        } finally {
            // Clean up the temporary file
            Files.deleteIfExists(tempPath);
        }

        // ---------- Part 2: non‑existent / unreadable file ----------
        // Create a File reference that does not exist
        File missingFile = new File("this_file_should_not_exist_12345.tmp");
        // Ensure it really does not exist
        assertFalse("Pre‑condition: file must not exist", missingFile.exists());

        // The method should return null when it cannot read the file
        String result = EncryptionUtilities.fastSHA1(missingFile);
        assertNull("fastSHA1 should return null for a missing/unreadable file", result);
    }

    // Helper to convert a byte array to a lower‑case hex string (the format used by EncryptionUtilities)
    private static String toHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(Character.forDigit((b >> 4) & 0xF, 16));
            sb.append(Character.forDigit(b & 0xF, 16));
        }
        return sb.toString();
    }
}
