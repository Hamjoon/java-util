package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;

import java.io.File;
import java.io.FileWriter;
import java.security.MessageDigest;
import java.util.Formatter;

import static org.junit.Assert.*;

public class EncryptionUtilities_fastMD5_1_SUTest {

    @Test
    public void testFastMD5() throws Exception {
        // ---------- Test 1: known non‑empty content ----------
        String content = "The quick brown fox jumps over the lazy dog";
        File tempFile = File.createTempFile("md5test", ".txt");
        tempFile.deleteOnExit();

        try (FileWriter fw = new FileWriter(tempFile)) {
            fw.write(content);
        }

        // Expected MD5 using JDK MessageDigest (lower‑case hex)
        MessageDigest md = MessageDigest.getInstance("MD5");
        byte[] expectedBytes = md.digest(content.getBytes("UTF-8"));
        String expectedHash = bytesToHex(expectedBytes).toLowerCase();

        // Actual MD5 from the utility under test (normalize to lower‑case)
        String actualHash = EncryptionUtilities.fastMD5(tempFile).toLowerCase();
        assertEquals("MD5 hash of known content should match", expectedHash, actualHash);

        // ---------- Test 2: empty file ----------
        File emptyFile = File.createTempFile("md5empty", ".txt");
        emptyFile.deleteOnExit(); // file is already empty

        // MD5 of an empty byte array is a well‑known constant (lower‑case)
        String emptyExpected = "d41d8cd98f00b204e9800998ecf8427e";
        String emptyActual = EncryptionUtilities.fastMD5(emptyFile).toLowerCase();
        assertEquals("MD5 hash of an empty file should match the known constant",
                emptyExpected, emptyActual);
    }

    // Helper to convert a byte array to a hex string
    private static String bytesToHex(byte[] bytes) {
        Formatter formatter = new Formatter();
        for (byte b : bytes) {
            formatter.format("%02x", b);
        }
        String hex = formatter.toString();
        formatter.close();
        return hex;
    }
}
