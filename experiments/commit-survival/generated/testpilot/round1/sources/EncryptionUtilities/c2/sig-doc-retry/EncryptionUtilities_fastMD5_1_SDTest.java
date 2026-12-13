package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Tests for {@link EncryptionUtilities#fastMD5(java.io.File)}.
 */
public class EncryptionUtilities_fastMD5_1_SDTest {

    @Test
    public void testFastMD5() throws IOException, NoSuchAlgorithmException {
        // ----- 1. Test a file with known content -----
        File contentFile = File.createTempFile("fastMD5Test", ".txt");
        contentFile.deleteOnExit();

        byte[] data = "Hello World".getBytes("UTF-8");
        try (FileOutputStream out = new FileOutputStream(contentFile)) {
            out.write(data);
        }

        // Expected MD5 using the JDK MessageDigest (lower‑case hex)
        MessageDigest md = MessageDigest.getInstance("MD5");
        byte[] expectedBytes = md.digest(data);
        StringBuilder sb = new StringBuilder(2 * expectedBytes.length);
        for (byte b : expectedBytes) {
            sb.append(String.format("%02x", b & 0xff));
        }
        String expectedMD5 = sb.toString();

        // Actual MD5 from the utility method (may be upper‑case)
        String actualMD5 = EncryptionUtilities.fastMD5(contentFile);

        // Compare case‑insensitively to avoid failures due to hex‑case differences
        assertEquals("MD5 of file with content should match JDK calculation",
                expectedMD5.toLowerCase(),
                actualMD5.toLowerCase());

        // ----- 2. Test an empty file (edge case) -----
        File emptyFile = File.createTempFile("fastMD5Empty", ".txt");
        emptyFile.deleteOnExit();
        // Ensure the file is empty
        Files.write(emptyFile.toPath(), new byte[0]);

        // MD5 of an empty byte array is a well‑known constant (lower‑case)
        String emptyMD5 = "d41d8cd98f00b204e9800998ecf8427e";
        String actualEmptyMD5 = EncryptionUtilities.fastMD5(emptyFile);
        assertEquals("MD5 of an empty file should be the known empty MD5 value",
                emptyMD5,
                actualEmptyMD5.toLowerCase());
    }
}
