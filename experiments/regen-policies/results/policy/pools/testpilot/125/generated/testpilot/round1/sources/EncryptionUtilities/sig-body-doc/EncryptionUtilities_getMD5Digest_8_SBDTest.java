package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link EncryptionUtilities#getMD5Digest()}.
 */
public class EncryptionUtilities_getMD5Digest_8_SBDTest {

    @Test
    public void testGetMD5Digest() {
        // Obtain the MD5 MessageDigest instance
        MessageDigest md = EncryptionUtilities.getMD5Digest();

        // Basic sanity checks
        assertNotNull("The returned MessageDigest should not be null", md);
        assertEquals("The MessageDigest algorithm should be MD5", "MD5", md.getAlgorithm());

        // Compute the MD5 hash of a known string and compare with the expected value
        byte[] result = md.digest("test".getBytes(StandardCharsets.UTF_8));
        String hexResult = bytesToHex(result);
        assertEquals("MD5 hash of \"test\" does not match expected value",
                "098f6bcd4621d373cade4e832627b4f6", hexResult);
    }

    // Helper to convert a byte array to a lower‑case hex string
    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }
}
