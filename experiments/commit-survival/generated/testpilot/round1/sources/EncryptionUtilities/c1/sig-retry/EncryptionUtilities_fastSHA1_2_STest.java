package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link EncryptionUtilities#fastSHA1(File)}.
 */
public class EncryptionUtilities_fastSHA1_2_STest {

    @Test
    public void testFastSHA1() throws IOException, NoSuchAlgorithmException {
        // 1. Create a temporary file with known content.
        File temp = File.createTempFile("fastSHA1Test", ".txt");
        temp.deleteOnExit();

        String content = "The quick brown fox jumps over the lazy dog";
        try (FileWriter writer = new FileWriter(temp)) {
            writer.write(content);
        }

        // 2. Compute the expected SHA‑1 using the JDK MessageDigest.
        MessageDigest md = MessageDigest.getInstance("SHA-1");
        byte[] digest = md.digest(content.getBytes(StandardCharsets.UTF_8));
        StringBuilder sb = new StringBuilder(digest.length * 2);
        for (byte b : digest) {
            sb.append(String.format("%02x", b));
        }
        // EncryptionUtilities.fastSHA1 returns the hash in upper‑case hex,
        // so we normalise the expected value to upper case as well.
        String expected = sb.toString().toUpperCase();

        // 3. Call the method under test.
        String actual = EncryptionUtilities.fastSHA1(temp);

        // 4. Verify that the returned hash matches the expected value.
        assertEquals("SHA‑1 hash of the file does not match the expected value", expected, actual);

        // 5. Also verify that an empty file yields the known SHA‑1 for empty input.
        File empty = File.createTempFile("fastSHA1Empty", ".txt");
        empty.deleteOnExit();
        // Ensure the file is empty.
        try (FileWriter w = new FileWriter(empty)) {
            w.write("");
        }
        String emptyHash = EncryptionUtilities.fastSHA1(empty);
        // SHA‑1 of zero‑length input is a well‑known constant (lower‑case form shown here).
        // Convert it to upper case to match the method's output.
        String expectedEmpty = "da39a3ee5e6b4b0d3255bfef95601890afd80709".toUpperCase();
        assertEquals("SHA‑1 hash of an empty file does not match the expected value", expectedEmpty, emptyHash);
    }
}
