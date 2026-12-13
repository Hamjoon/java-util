package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.FileOutputStream;
import java.nio.file.Files;
import java.security.MessageDigest;

public class EncryptionUtilities_fastSHA512_4_SBDUTest {

    @Test
    public void testFastSHA512() throws Exception {
        // ----- Part 1: verify correct hash for a real file -----
        // Create a temporary file with known content
        File tempFile = Files.createTempFile("fastSHA512Test", ".txt").toFile();
        try (FileOutputStream out = new FileOutputStream(tempFile)) {
            byte[] data = "The quick brown fox jumps over the lazy dog".getBytes("UTF-8");
            out.write(data);
        }

        // Compute expected SHA‑512 using the JDK MessageDigest (lower‑case hex)
        MessageDigest md = MessageDigest.getInstance("SHA-512");
        byte[] fileBytes = Files.readAllBytes(tempFile.toPath());
        byte[] digest = md.digest(fileBytes);
        StringBuilder sb = new StringBuilder(digest.length * 2);
        for (byte b : digest) {
            sb.append(String.format("%02x", b));
        }
        String expectedHash = sb.toString();   // lower‑case hex string

        // Call the method under test
        String actualHash = EncryptionUtilities.fastSHA512(tempFile);
        assertNotNull("fastSHA512 should not return null for an existing file", actualHash);

        // Normalize the actual hash to lower‑case before comparison (EncryptionUtilities returns upper‑case)
        assertEquals("SHA‑512 hash should match the JDK calculation",
                     expectedHash,
                     actualHash.toLowerCase());

        // ----- Part 2: verify handling of a non‑existent file -----
        File missing = new File(tempFile.getParentFile(), "definitelyDoesNotExist.tmp");
        assertFalse("File should not exist before test", missing.exists());

        String missingHash = EncryptionUtilities.fastSHA512(missing);
        assertNull("fastSHA512 should return null for a missing file", missingHash);
    }
}
