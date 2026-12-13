package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.security.MessageDigest;

import static org.junit.Assert.*;

public class EncryptionUtilities_fastMD5_1_SUTest {

    @Test
    public void testFastMD5() throws Exception {
        // Arrange – create a temporary file with known content
        String content = "The quick brown fox jumps over the lazy dog";
        File tempFile = File.createTempFile("md5test", ".txt");
        try {
            Files.write(tempFile.toPath(), content.getBytes());

            // Compute the expected MD5 using the JDK MessageDigest
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] expectedBytes = md.digest(content.getBytes());
            StringBuilder sb = new StringBuilder(expectedBytes.length * 2);
            for (byte b : expectedBytes) {
                sb.append(String.format("%02x", b));
            }
            String expectedMd5 = sb.toString(); // lower‑case hex string

            // Act – invoke the method under test
            String actualMd5 = EncryptionUtilities.fastMD5(tempFile);

            // Assert – the hash strings must match (case‑insensitive)
            assertNotNull("fastMD5 should not return null for an existing file", actualMd5);
            assertTrue(
                "MD5 hash computed by fastMD5 does not match expected value",
                expectedMd5.equalsIgnoreCase(actualMd5)
            );
        } finally {
            // Clean‑up the temporary file
            if (tempFile.exists()) {
                assertTrue("Failed to delete temporary test file", tempFile.delete());
            }
        }
    }
}
