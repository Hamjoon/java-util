package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.math.BigInteger;

public class EncryptionUtilities_fastMD5_1_SBTest {

    @Test
    public void testFastMD5() throws IOException, NoSuchAlgorithmException {
        // ----- Part 1: verify correct MD5 for an existing file -----
        // Create a temporary file with known content
        File tempFile = Files.createTempFile("md5test", ".txt").toFile();
        try {
            byte[] content = "The quick brown fox jumps over the lazy dog".getBytes("UTF-8");
            Files.write(tempFile.toPath(), content);

            // Compute expected MD5 using the standard JDK MessageDigest
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] digest = md.digest(content);
            String expected = String.format("%032x", new BigInteger(1, digest));

            // Call the method under test
            String actual = EncryptionUtilities.fastMD5(tempFile);

            // fastMD5 may return uppercase hex; normalize to lowercase for comparison
            assertEquals("MD5 hash should match the expected value",
                         expected,
                         actual != null ? actual.toLowerCase() : null);
        } finally {
            // Ensure the temporary file is removed
            tempFile.delete();
        }

        // ----- Part 2: verify null is returned for a non‑existent file -----
        File missingFile = new File(tempFile.getParentFile(), "definitely_not_here_12345.tmp");
        assertFalse("File must not exist for this part of the test", missingFile.exists());

        String resultForMissing = EncryptionUtilities.fastMD5(missingFile);
        assertNull("fastMD5 should return null when the file does not exist", resultForMissing);
    }
}
