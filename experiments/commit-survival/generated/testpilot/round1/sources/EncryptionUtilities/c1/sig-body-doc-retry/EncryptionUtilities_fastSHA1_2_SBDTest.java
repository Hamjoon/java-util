package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Tests for {@link EncryptionUtilities#fastSHA1(File)}.
 */
public class EncryptionUtilities_fastSHA1_2_SBDTest {

    @Test
    public void testFastSHA1() throws IOException, NoSuchAlgorithmException {
        // ----- 1. Prepare a temporary file with known content -----
        String content = "The quick brown fox jumps over the lazy dog";
        File tempFile = Files.createTempFile("fastSHA1Test", ".txt").toFile();
        try (FileOutputStream out = new FileOutputStream(tempFile)) {
            out.write(content.getBytes("UTF-8"));
        }

        // ----- 2. Compute the expected SHA‑1 using the JDK MessageDigest -----
        MessageDigest md = MessageDigest.getInstance("SHA-1");
        byte[] expectedBytes = md.digest(content.getBytes("UTF-8"));
        StringBuilder sb = new StringBuilder(expectedBytes.length * 2);
        for (byte b : expectedBytes) {
            sb.append(String.format("%02x", b));
        }
        // EncryptionUtilities.fastSHA1 returns the hash in upper‑case hex,
        // so normalise the expected value to upper case as well.
        String expectedSha1 = sb.toString().toUpperCase();

        // ----- 3. Invoke the method under test -----
        String actualSha1 = EncryptionUtilities.fastSHA1(tempFile);

        // ----- 4. Verify the result -----
        assertNotNull("fastSHA1 should not return null for an existing readable file", actualSha1);
        assertThat("SHA‑1 hash should match the JDK calculation", actualSha1, equalTo(expectedSha1));

        // ----- 5. Verify behaviour for a non‑existent file (should return null) -----
        File missing = new File(tempFile.getParentFile(),
                "nonexistent_" + System.nanoTime());
        assertFalse("The test file must not exist", missing.exists());
        String missingResult = EncryptionUtilities.fastSHA1(missing);
        assertNull("fastSHA1 should return null when the file cannot be opened", missingResult);
    }
}
