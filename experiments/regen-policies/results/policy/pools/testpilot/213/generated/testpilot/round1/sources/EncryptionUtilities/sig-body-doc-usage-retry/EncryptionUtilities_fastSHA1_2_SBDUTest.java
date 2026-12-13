package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.math.BigInteger;

public class EncryptionUtilities_fastSHA1_2_SBDUTest {

    @Test
    public void testFastSHA1() throws IOException, NoSuchAlgorithmException {
        // ----- Part 1: verify correct hash for a real file -----
        // Create a temporary file with deterministic content
        File tempFile = Files.createTempFile("sha1test", ".txt").toFile();
        try (FileOutputStream out = new FileOutputStream(tempFile)) {
            out.write("The quick brown fox jumps over the lazy dog".getBytes("UTF-8"));
        }

        // Compute expected SHA‑1 using the JDK MessageDigest
        MessageDigest md = MessageDigest.getInstance("SHA-1");
        byte[] data = Files.readAllBytes(tempFile.toPath());
        byte[] digest = md.digest(data);
        String expected = String.format("%040x", new BigInteger(1, digest));

        // Call the method under test
        String actual = EncryptionUtilities.fastSHA1(tempFile);

        // Verify the hash matches (case‑insensitive, because fastSHA1 returns upper‑case hex)
        assertEquals("SHA‑1 hash of the temporary file should match JDK calculation",
                     expected.toLowerCase(),
                     actual.toLowerCase());

        // Clean up the temporary file
        assertTrue("Temporary file should be deleted", tempFile.delete());

        // ----- Part 2: verify null is returned for a non‑existent file -----
        File missing = new File(tempFile.getParentFile(),
                "does_not_exist_" + System.nanoTime() + ".dat");
        assertFalse("File must not exist before test", missing.exists());

        String missingResult = EncryptionUtilities.fastSHA1(missing);
        assertNull("fastSHA1 should return null when the file cannot be read", missingResult);
    }
}
