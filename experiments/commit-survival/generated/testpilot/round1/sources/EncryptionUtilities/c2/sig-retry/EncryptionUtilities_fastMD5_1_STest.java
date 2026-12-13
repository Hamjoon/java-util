package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.math.BigInteger;

/**
 * Tests for {@link EncryptionUtilities#fastMD5(File)}.
 */
public class EncryptionUtilities_fastMD5_1_STest {

    @Test
    public void testFastMD5() throws IOException, NoSuchAlgorithmException {
        // Arrange: create a temporary file with known content
        File tempFile = File.createTempFile("fastMD5Test", ".txt");
        tempFile.deleteOnExit();
        String content = "The quick brown fox jumps over the lazy dog";
        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write(content);
        }

        // Act: compute MD5 using the method under test
        String fastMD5Result = EncryptionUtilities.fastMD5(tempFile);

        // Compute expected MD5 using standard Java API
        MessageDigest md = MessageDigest.getInstance("MD5");
        md.update(content.getBytes("UTF-8"));
        byte[] digest = md.digest();
        // Convert to 32‑character hex string (lower‑case) and then to upper‑case
        // because EncryptionUtilities.fastMD5 returns an upper‑case hex string.
        String expected = String.format("%032x", new BigInteger(1, digest)).toUpperCase();

        // Assert: the fastMD5 result matches the expected hash
        assertThat("fastMD5 should return the correct MD5 hash of the file",
                fastMD5Result, is(equalTo(expected)));
    }
}
