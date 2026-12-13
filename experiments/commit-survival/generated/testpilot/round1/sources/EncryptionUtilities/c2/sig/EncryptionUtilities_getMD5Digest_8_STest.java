package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link EncryptionUtilities#getMD5Digest()}.
 */
public class EncryptionUtilities_getMD5Digest_8_STest {

    @Test
    public void testGetMD5Digest() throws Exception {
        // Obtain two separate MessageDigest instances
        MessageDigest md1 = EncryptionUtilities.getMD5Digest();
        MessageDigest md2 = EncryptionUtilities.getMD5Digest();

        // Basic sanity checks
        assertNotNull("Digest should not be null", md1);
        assertEquals("Algorithm name should be MD5", "MD5", md1.getAlgorithm());
        assertNotSame("Two calls should return distinct instances", md1, md2);

        // Verify that the digest produces the correct MD5 hash for a known input
        byte[] input = "test".getBytes(StandardCharsets.UTF_8);
        byte[] result = md1.digest(input);
        String hexResult = bytesToHex(result);
        assertEquals("MD5 hash of \"test\" is incorrect",
                "098f6bcd4621d373cade4e832627b4f6", hexResult);

        // Ensure the second instance works identically
        byte[] result2 = md2.digest(input);
        assertArrayEquals("Both digests should produce the same bytes", result, result2);
    }

    // Helper to convert a byte array to a lower‑case hex string
    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(Character.forDigit((b >> 4) & 0xF, 16));
            sb.append(Character.forDigit(b & 0xF, 16));
        }
        return sb.toString();
    }
}
