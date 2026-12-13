package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/**
 * Tests for {@link EncryptionUtilities#fastMD5(java.io.File)}.
 */
public class EncryptionUtilities_fastMD5_1_SBDTest {

    @Test
    public void testFastMD5() throws Exception {
        // ----- 1. Verify correct MD5 for a real file -----
        File tempFile = File.createTempFile("md5test", ".txt");
        tempFile.deleteOnExit();

        String content = "The quick brown fox jumps over the lazy dog";
        try (FileOutputStream out = new FileOutputStream(tempFile)) {
            out.write(content.getBytes(StandardCharsets.UTF_8));
        }

        // Expected MD5 using the JDK MessageDigest (lower‑case hex)
        MessageDigest md = MessageDigest.getInstance("MD5");
        md.update(content.getBytes(StandardCharsets.UTF_8));
        String expected = toHex(md.digest());

        // Actual MD5 from the utility method (may be upper‑case)
        String actual = EncryptionUtilities.fastMD5(tempFile);
        // Normalise to lower‑case so the comparison is case‑insensitive
        if (actual != null) {
            actual = actual.toLowerCase();
        }

        assertEquals("MD5 hash should match the JDK calculation", expected, actual);

        // ----- 2. Verify handling of a non‑existent file -----
        File missingFile = new File(tempFile.getParentFile(),
                "nonexistent_" + System.nanoTime() + ".txt");
        assertFalse("File must not exist for this part of the test", missingFile.exists());

        String missingResult = EncryptionUtilities.fastMD5(missingFile);
        assertNull("fastMD5 should return null for a missing file", missingResult);
    }

    /** Helper to convert a byte array to a lower‑case hex string. */
    private static String toHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(Character.forDigit((b >> 4) & 0xF, 16));
            sb.append(Character.forDigit(b & 0xF, 16));
        }
        return sb.toString();
    }
}
