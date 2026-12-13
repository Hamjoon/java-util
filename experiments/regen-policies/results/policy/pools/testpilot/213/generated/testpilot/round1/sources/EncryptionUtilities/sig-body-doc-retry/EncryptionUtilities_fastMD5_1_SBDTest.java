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

public class EncryptionUtilities_fastMD5_1_SBDTest {

    @Test
    public void testFastMD5() throws IOException, NoSuchAlgorithmException {
        // ----- Part 1: Verify correct MD5 for a real file -----
        // Create a temporary file with known content
        File tempFile = Files.createTempFile("md5test", ".txt").toFile();
        try {
            String content = "The quick brown fox jumps over the lazy dog";
            try (FileOutputStream out = new FileOutputStream(tempFile)) {
                out.write(content.getBytes("UTF-8"));
            }

            // Compute expected MD5 using standard MessageDigest
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] expectedBytes = md.digest(content.getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder(2 * expectedBytes.length);
            for (byte b : expectedBytes) {
                sb.append(String.format("%02x", b & 0xff));
            }
            String expectedHex = sb.toString();

            // Call the method under test
            String actualHex = EncryptionUtilities.fastMD5(tempFile);

            // The implementation may return upper‑case hex; compare case‑insensitively
            assertEquals("MD5 hash should match the expected value (case‑insensitive)",
                         expectedHex.toLowerCase(),
                         actualHex == null ? null : actualHex.toLowerCase());
        } finally {
            // Clean up the temporary file
            tempFile.delete();
        }

        // ----- Part 2: Verify null is returned for a non‑existent file -----
        File missingFile = new File("this_file_should_not_exist_12345.tmp");
        // Ensure the file truly does not exist
        if (missingFile.exists()) {
            missingFile.delete();
        }
        String result = EncryptionUtilities.fastMD5(missingFile);
        assertNull("fastMD5 should return null when the file cannot be read", result);
    }
}
