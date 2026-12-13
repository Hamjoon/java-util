package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link EncryptionUtilities#getMD5Digest()}.
 */
public class EncryptionUtilities_getMD5Digest_8_SDTest {

    @Test
    public void testGetMD5Digest() throws Exception {
        // Obtain a MessageDigest instance for MD5
        MessageDigest md = EncryptionUtilities.getMD5Digest();
        assertNotNull("The returned MessageDigest should not be null", md);
        assertEquals("The MessageDigest algorithm should be MD5", "MD5", md.getAlgorithm());

        // Compute the MD5 hash of a known string and compare with the expected value
        byte[] input = "test".getBytes(StandardCharsets.UTF_8);
        byte[] digest = md.digest(input);
        String expectedHex = "098f6bcd4621d373cade4e832627b4f6";
        assertEquals("MD5 digest does not match expected value", expectedHex, bytesToHex(digest));

        // Verify that a second call returns a fresh, independent instance
        MessageDigest md2 = EncryptionUtilities.getMD5Digest();
        assertNotSame("Two calls should return distinct MessageDigest instances", md, md2);
        assertEquals("Second instance should also produce the correct MD5 hash",
                expectedHex, bytesToHex(md2.digest(input)));
    }

    // Helper method to convert a byte array to a lower‑case hex string
    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(Character.forDigit((b >> 4) & 0xF, 16));
            sb.append(Character.forDigit(b & 0xF, 16));
        }
        return sb.toString();
    }
}
