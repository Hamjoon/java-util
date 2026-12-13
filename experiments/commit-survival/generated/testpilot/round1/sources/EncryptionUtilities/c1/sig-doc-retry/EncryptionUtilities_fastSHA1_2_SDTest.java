package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Tests for {@link EncryptionUtilities#fastSHA1(File)}.
 */
public class EncryptionUtilities_fastSHA1_2_SDTest {

    @Test
    public void testFastSHA1() throws IOException, NoSuchAlgorithmException {
        // ---- Test 1: non‑empty file -------------------------------------------------
        byte[] data = "The quick brown fox jumps over the lazy dog".getBytes("UTF-8");
        File nonEmptyFile = File.createTempFile("fastSHA1Test", ".txt");
        try (FileOutputStream out = new FileOutputStream(nonEmptyFile)) {
            out.write(data);
        }

        // Expected SHA‑1 using standard MessageDigest
        MessageDigest md = MessageDigest.getInstance("SHA-1");
        byte[] expectedDigest = md.digest(data);
        String expectedHex = toHex(expectedDigest);

        // EncryptionUtilities.fastSHA1 returns an upper‑case hex string; normalise to lower‑case
        String actualHex = EncryptionUtilities.fastSHA1(nonEmptyFile).toLowerCase();
        assertEquals("SHA‑1 of non‑empty file does not match", expectedHex, actualHex);

        // ---- Test 2: empty file ----------------------------------------------------
        File emptyFile = File.createTempFile("fastSHA1Empty", ".txt");
        // No data written – file stays empty

        // SHA‑1 of an empty byte array is a well‑known constant
        String emptyExpected = "da39a3ee5e6b4b0d3255bfef95601890afd80709";
        String emptyActual = EncryptionUtilities.fastSHA1(emptyFile).toLowerCase();
        assertEquals("SHA‑1 of empty file does not match", emptyExpected, emptyActual);

        // Clean up temporary files
        nonEmptyFile.delete();
        emptyFile.delete();
    }

    /** Helper to convert a byte array to a lower‑case hex string. */
    private static String toHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(String.format("%02x", b & 0xff));
        }
        return sb.toString();
    }
}
