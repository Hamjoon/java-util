package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.FileOutputStream;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.util.Formatter;

public class EncryptionUtilities_fastSHA1_2_SUTest {

    @Test
    public void testFastSHA1() throws Exception {
        // ---- Test 1: non‑empty file -------------------------------------------------
        File nonEmpty = File.createTempFile("fastSHA1Test", ".txt");
        nonEmpty.deleteOnExit();
        byte[] data = "The quick brown fox jumps over the lazy dog".getBytes("UTF-8");
        try (FileOutputStream out = new FileOutputStream(nonEmpty)) {
            out.write(data);
        }

        // Expected SHA‑1 using JDK MessageDigest
        MessageDigest md = MessageDigest.getInstance("SHA-1");
        byte[] expectedBytes = md.digest(data);
        String expectedHex = toHex(expectedBytes);

        // Actual value from EncryptionUtilities
        String actualHex = EncryptionUtilities.fastSHA1(nonEmpty);
        assertEquals("SHA‑1 hash of non‑empty file does not match", expectedHex, actualHex);

        // ---- Test 2: empty file ----------------------------------------------------
        File empty = File.createTempFile("fastSHA1Empty", ".txt");
        empty.deleteOnExit();
        // No data written – file is empty

        // Expected SHA‑1 of empty byte array
        MessageDigest mdEmpty = MessageDigest.getInstance("SHA-1");
        byte[] expectedEmptyBytes = mdEmpty.digest(new byte[0]);
        String expectedEmptyHex = toHex(expectedEmptyBytes);

        String actualEmptyHex = EncryptionUtilities.fastSHA1(empty);
        assertEquals("SHA‑1 hash of empty file does not match", expectedEmptyHex, actualEmptyHex);
    }

    // Helper to convert a byte[] to a lower‑case hex string (matches typical output of EncryptionUtilities)
    private static String toHex(byte[] bytes) {
        try (Formatter formatter = new Formatter()) {
            for (byte b : bytes) {
                formatter.format("%02x", b);
            }
            return formatter.toString();
        }
    }
}
