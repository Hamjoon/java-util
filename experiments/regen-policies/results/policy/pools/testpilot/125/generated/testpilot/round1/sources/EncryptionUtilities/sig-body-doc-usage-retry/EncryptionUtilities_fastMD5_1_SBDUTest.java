package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.math.BigInteger;

public class EncryptionUtilities_fastMD5_1_SBDUTest {

    @Test
    public void testFastMD5() throws IOException, NoSuchAlgorithmException {
        // ----- Part 1: verify correct hash for a real file -----
        // Create a temporary file with known content
        File tempFile = Files.createTempFile("md5test", ".txt").toFile();
        try (FileOutputStream out = new FileOutputStream(tempFile)) {
            byte[] data = "The quick brown fox jumps over the lazy dog".getBytes(StandardCharsets.UTF_8);
            out.write(data);
        }

        // Compute expected MD5 using standard JDK MessageDigest
        MessageDigest md = MessageDigest.getInstance("MD5");
        byte[] expectedBytes = md.digest(Files.readAllBytes(tempFile.toPath()));
        String expectedHex = String.format("%032x", new BigInteger(1, expectedBytes));

        // Call the method under test
        String actualHex = EncryptionUtilities.fastMD5(tempFile);

        // Verify the hash matches (case‑insensitive, because fastMD5 may return upper‑case)
        assertEquals("MD5 hash should match the JDK calculation",
                expectedHex.toLowerCase(),
                actualHex == null ? null : actualHex.toLowerCase());

        // ----- Part 2: verify null is returned for a non‑existent file -----
        File missing = new File(tempFile.getParentFile(), "definitely_missing_12345.tmp");
        // Ensure the file truly does not exist
        assertFalse("Test precondition: file must not exist", missing.exists());

        String missingResult = EncryptionUtilities.fastMD5(missing);
        assertNull("fastMD5 should return null when the file cannot be read", missingResult);
    }
}
