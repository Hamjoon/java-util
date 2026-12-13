package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link EncryptionUtilities#fastSHA1(File)}.
 */
public class EncryptionUtilities_fastSHA1_2_SUTest {

    @Test
    public void testFastSHA1() throws Exception {
        // ----- Test with known non‑empty content -----
        File nonEmpty = File.createTempFile("fastSHA1Test", ".txt");
        nonEmpty.deleteOnExit();

        byte[] data = "The quick brown fox jumps over the lazy dog".getBytes(StandardCharsets.UTF_8);
        Files.write(nonEmpty.toPath(), data);

        // Expected SHA‑1 using the JDK MessageDigest (uppercase hex to match the utility output)
        MessageDigest md = MessageDigest.getInstance("SHA-1");
        String expected = bytesToHex(md.digest(data));

        // Actual value from the utility under test
        String actual = EncryptionUtilities.fastSHA1(nonEmpty);
        assertEquals("SHA‑1 hash of known content should match", expected, actual);

        // ----- Test with an empty file -----
        File empty = File.createTempFile("fastSHA1Empty", ".txt");
        empty.deleteOnExit();
        Files.write(empty.toPath(), new byte[0]);

        MessageDigest mdEmpty = MessageDigest.getInstance("SHA-1");
        String expectedEmpty = bytesToHex(mdEmpty.digest(new byte[0]));
        String actualEmpty = EncryptionUtilities.fastSHA1(empty);
        assertEquals("SHA‑1 hash of an empty file should match", expectedEmpty, actualEmpty);
    }

    /** Helper to convert a byte array to an upper‑case hex string (matches EncryptionUtilities output). */
    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(String.format("%02X", b));
        }
        return sb.toString();
    }
}
