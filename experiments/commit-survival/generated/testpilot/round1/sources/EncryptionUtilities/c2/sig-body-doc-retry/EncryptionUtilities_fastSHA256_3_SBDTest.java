package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class EncryptionUtilities_fastSHA256_3_SBDTest {

    @Test
    public void testFastSHA256() throws IOException, NoSuchAlgorithmException {
        // ----- part 1: verify correct hash for a real file -----
        // create a temporary file with known content
        File temp = Files.createTempFile("sha256-test", ".txt").toFile();
        try {
            byte[] data = "The quick brown fox jumps over the lazy dog".getBytes(StandardCharsets.UTF_8);
            Files.write(temp.toPath(), data);

            // compute expected SHA‑256 using JDK MessageDigest
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(data);
            StringBuilder sb = new StringBuilder(digest.length * 2);
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            String expected = sb.toString(); // lower‑case hex

            // invoke the method under test
            String actual = EncryptionUtilities.fastSHA256(temp);
            // EncryptionUtilities may return upper‑case hex; normalise both to lower case
            actual = actual == null ? null : actual.toLowerCase();

            // assert that the hashes match
            assertEquals("SHA‑256 hash should match the JDK calculation", expected, actual);
        } finally {
            // clean up the temporary file
            temp.delete();
        }

        // ----- part 2: verify that a non‑existent file yields null -----
        File missing = new File("this_file_does_not_exist_12345.tmp");
        assertFalse("File should not exist before test", missing.exists());

        String resultForMissing = EncryptionUtilities.fastSHA256(missing);
        assertNull("fastSHA256 should return null when the file cannot be read", resultForMissing);
    }
}
