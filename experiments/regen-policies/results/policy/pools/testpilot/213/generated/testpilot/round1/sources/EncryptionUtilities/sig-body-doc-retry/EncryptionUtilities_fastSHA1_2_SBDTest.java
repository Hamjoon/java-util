package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.math.BigInteger;

public class EncryptionUtilities_fastSHA1_2_SBDTest {

    @Test
    public void testFastSHA1() throws IOException, NoSuchAlgorithmException {
        // ----- Part 1: verify correct hash for a real file -----
        // Create a temporary file with known content
        File tempFile = File.createTempFile("fastSHA1Test", ".txt");
        try {
            byte[] content = "The quick brown fox jumps over the lazy dog".getBytes(StandardCharsets.UTF_8);
            Files.write(tempFile.toPath(), content);

            // Compute expected SHA‑1 using standard JDK MessageDigest
            MessageDigest md = MessageDigest.getInstance("SHA-1");
            byte[] expectedBytes = md.digest(content);
            String expectedHash = String.format("%040x", new BigInteger(1, expectedBytes));

            // Call the method under test
            String actualHash = EncryptionUtilities.fastSHA1(tempFile);

            // The implementation may return upper‑case hex; normalise both strings to lower‑case
            assertEquals(
                "SHA‑1 hash of the temporary file should match the JDK calculation",
                expectedHash.toLowerCase(),
                actualHash == null ? null : actualHash.toLowerCase()
            );
        } finally {
            // Ensure the temporary file is deleted even if the test fails
            tempFile.delete();
        }

        // ----- Part 2: verify null is returned for a non‑existent file -----
        File missingFile = new File("nonexistent_" + System.nanoTime());
        assertFalse("The test file must not exist", missingFile.exists());

        String resultForMissing = EncryptionUtilities.fastSHA1(missingFile);
        assertNull("fastSHA1 should return null when the file cannot be read", resultForMissing);
    }
}
