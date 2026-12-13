package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.io.FileWriter;
import java.security.MessageDigest;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;

public class EncryptionUtilities_fastSHA1_2_STest {

    @Test
    public void testFastSHA1() throws Exception {
        // Arrange: create a temporary file with known content
        File tempFile = File.createTempFile("fastSHA1Test", ".txt");
        tempFile.deleteOnExit();

        String content = "The quick brown fox jumps over the lazy dog";
        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write(content);
        }

        // Compute the expected SHA‑1 hash using the JDK MessageDigest
        MessageDigest md = MessageDigest.getInstance("SHA-1");
        md.update(content.getBytes(StandardCharsets.UTF_8));
        byte[] digest = md.digest();
        // Normalise to lower‑case to avoid case‑sensitivity issues
        String expectedHash = String.format("%040x", new BigInteger(1, digest)).toLowerCase();

        // Act: invoke the method under test
        String actualHash = EncryptionUtilities.fastSHA1(tempFile).toLowerCase();

        // Assert: the hash returned by fastSHA1 must match the expected value (case‑insensitive)
        assertEquals("SHA‑1 hash of the file content should match the JDK calculation",
                     expectedHash, actualHash);
    }
}
