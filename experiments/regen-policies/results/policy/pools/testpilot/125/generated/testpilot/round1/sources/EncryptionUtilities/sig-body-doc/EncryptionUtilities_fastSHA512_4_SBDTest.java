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

/**
 * Tests for {@link EncryptionUtilities#fastSHA512(File)}.
 */
public class EncryptionUtilities_fastSHA512_4_SBDTest {

    @Test
    public void testFastSHA512() throws IOException, NoSuchAlgorithmException {
        // ----- 1. Prepare a temporary file with known content -----
        File tempFile = Files.createTempFile("fastSHA512Test", ".txt").toFile();
        try (FileOutputStream out = new FileOutputStream(tempFile)) {
            out.write("The quick brown fox jumps over the lazy dog".getBytes("UTF-8"));
        }

        // ----- 2. Compute the expected SHA‑512 hash using JDK MessageDigest -----
        MessageDigest md = MessageDigest.getInstance("SHA-512");
        byte[] data = Files.readAllBytes(tempFile.toPath());
        byte[] digest = md.digest(data);
        String expectedHex = toHex(digest);

        // ----- 3. Invoke the method under test -----
        String actualHex = EncryptionUtilities.fastSHA512(tempFile);

        // ----- 4. Verify the hash matches the expected value -----
        assertEquals("SHA‑512 hash of the file should match the JDK calculation", expectedHex, actualHex);

        // ----- 5. Verify behaviour for a non‑existent file (should return null) -----
        File missing = new File(tempFile.getParentFile(), "does-not-exist-" + System.nanoTime());
        assertFalse("File must not exist for this part of the test", missing.exists());
        assertNull("fastSHA512 should return null for a missing file", EncryptionUtilities.fastSHA512(missing));

        // ----- 6. Clean up -----
        assertTrue("Temporary file should be deletable", tempFile.delete());
    }

    /** Helper to convert a byte array to a lower‑case hexadecimal string. */
    private static String toHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(Character.forDigit((b >> 4) & 0xF, 16));
            sb.append(Character.forDigit(b & 0xF, 16));
        }
        return sb.toString();
    }
}
