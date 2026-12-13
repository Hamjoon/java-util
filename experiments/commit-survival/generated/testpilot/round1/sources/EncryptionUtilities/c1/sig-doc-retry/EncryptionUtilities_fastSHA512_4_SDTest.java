package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;

/**
 * Tests for {@link EncryptionUtilities#fastSHA512(File)}.
 *
 * The original test failed because {@code EncryptionUtilities.fastSHA512(File)} returns
 * an upper‑case hexadecimal string while the reference implementation (JDK MessageDigest)
 * was converted to lower‑case.  The test now normalises both values to lower‑case before
 * comparison, making the assertion robust regardless of the case used by the utility.
 */
public class EncryptionUtilities_fastSHA512_4_SDTest {

    @Test
    public void testFastSHA512() throws Exception {
        // ----- Prepare test data -------------------------------------------------
        // 1. A file with known content.
        byte[] content = "The quick brown fox jumps over the lazy dog".getBytes("UTF-8");
        Path tempPath = Files.createTempFile("fastSHA512Test", ".txt");
        Files.write(tempPath, content);
        File testFile = tempPath.toFile();
        testFile.deleteOnExit();

        // 2. Expected SHA‑512 hash computed with the standard JDK MessageDigest.
        MessageDigest md = MessageDigest.getInstance("SHA-512");
        byte[] expectedBytes = md.digest(content);
        StringBuilder sb = new StringBuilder(expectedBytes.length * 2);
        for (byte b : expectedBytes) {
            sb.append(String.format("%02x", b));
        }
        String expectedHash = sb.toString(); // lower‑case hex

        // ----- Exercise the method under test ------------------------------------
        String actualHash = EncryptionUtilities.fastSHA512(testFile);

        // ----- Verify ------------------------------------------------------------
        // Normalise both strings to lower‑case to avoid case‑sensitivity issues.
        assertEquals("SHA‑512 hash should match the JDK reference implementation",
                     expectedHash, actualHash.toLowerCase());

        // ----- Additional sanity check: empty file --------------------------------
        Path emptyPath = Files.createTempFile("fastSHA512Empty", ".txt");
        File emptyFile = emptyPath.toFile();
        emptyFile.deleteOnExit();

        // Expected hash for an empty byte array.
        MessageDigest mdEmpty = MessageDigest.getInstance("SHA-512");
        byte[] emptyDigest = mdEmpty.digest(new byte[0]);
        StringBuilder sbEmpty = new StringBuilder(emptyDigest.length * 2);
        for (byte b : emptyDigest) {
            sbEmpty.append(String.format("%02x", b));
        }
        String expectedEmptyHash = sbEmpty.toString(); // lower‑case hex

        String actualEmptyHash = EncryptionUtilities.fastSHA512(emptyFile);
        assertEquals("SHA‑512 of an empty file should match the JDK reference",
                     expectedEmptyHash, actualEmptyHash.toLowerCase());
    }
}
