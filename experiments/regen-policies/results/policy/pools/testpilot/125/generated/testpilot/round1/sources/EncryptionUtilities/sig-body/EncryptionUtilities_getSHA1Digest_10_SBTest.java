package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;

public class EncryptionUtilities_getSHA1Digest_10_SBTest {

    @Test
    public void testGetSHA1Digest() throws Exception {
        // Obtain a SHA‑1 MessageDigest instance
        MessageDigest md = EncryptionUtilities.getSHA1Digest();
        assertNotNull("Digest should not be null", md);
        assertEquals("Algorithm name should be SHA-1", "SHA-1", md.getAlgorithm());

        // Compute the SHA‑1 of a known string and compare with the expected value
        byte[] data = "abc".getBytes(StandardCharsets.UTF_8);
        md.update(data);
        byte[] digest = md.digest();
        String expectedHex = "a9993e364706816aba3e25717850c26c9cd0d89d";
        assertEquals("SHA‑1 digest does not match expected value", expectedHex, toHex(digest));

        // Verify that a second call returns a distinct MessageDigest instance
        MessageDigest md2 = EncryptionUtilities.getSHA1Digest();
        assertNotSame("Each call should return a new MessageDigest instance", md, md2);
        md2.update(data);
        assertArrayEquals("Both digests should produce the same result", digest, md2.digest());
    }

    // Helper to convert a byte array to a lower‑case hex string
    private static String toHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(Character.forDigit((b >> 4) & 0xF, 16));
            sb.append(Character.forDigit(b & 0xF, 16));
        }
        return sb.toString();
    }
}
