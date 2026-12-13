package com.cedarsoftware.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class EncryptionUtilities_fastSHA256_3_SDTest {

    @Test
    public void testFastSHA256() throws IOException, NoSuchAlgorithmException {
        // ----- 1. Verify correct hash for a known file -----
        // Create a temporary file with deterministic content
        File tempFile = Files.createTempFile("fastSHA256Test", ".txt").toFile();
        try (FileOutputStream out = new FileOutputStream(tempFile)) {
            out.write("Hello World".getBytes("UTF-8"));
        }

        // Compute expected SHA‑256 using the JDK MessageDigest
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        byte[] data = Files.readAllBytes(tempFile.toPath());
        byte[] digest = md.digest(data);
        StringBuilder sb = new StringBuilder(digest.length * 2);
        for (byte b : digest) {
            sb.append(String.format("%02x", b));
        }
        String expectedHash = sb.toString(); // lower‑case hex

        // Call the method under test
        String actualHash = EncryptionUtilities.fastSHA256(tempFile);

        // Normalize both hashes to lower case before comparison (fastSHA256 may return upper‑case hex)
        assertEquals(
                "SHA‑256 hash of the temporary file should match the JDK calculation",
                expectedHash,
                actualHash != null ? actualHash.toLowerCase() : null
        );

        // ----- 2. Verify handling of a non‑existent file -----
        File nonExistent = new File(tempFile.getParentFile(), "does_not_exist_12345.tmp");
        assertFalse("File should not exist before test", nonExistent.exists());

        String nullResult = EncryptionUtilities.fastSHA256(nonExistent);
        assertNull("fastSHA256 should return null for a file that cannot be read", nullResult);
    }
}
