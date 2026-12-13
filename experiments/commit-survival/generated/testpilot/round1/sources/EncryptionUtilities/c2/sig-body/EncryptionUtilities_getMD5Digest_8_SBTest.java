package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link EncryptionUtilities#getMD5Digest()}.
 */
public class EncryptionUtilities_getMD5Digest_8_SBTest {

    @Test
    public void testGetMD5Digest() throws Exception {
        // Obtain the MD5 MessageDigest instance
        MessageDigest md = EncryptionUtilities.getMD5Digest();

        // Verify that the instance is not null and uses the MD5 algorithm
        assertNotNull("MessageDigest should not be null", md);
        assertEquals("Algorithm should be MD5", "MD5", md.getAlgorithm());

        // Compute the MD5 hash of a known string and compare with the expected value
        byte[] result = md.digest("test".getBytes(StandardCharsets.UTF_8));
        String hex = toHex(result);
        assertEquals("MD5 hash of \"test\" is incorrect",
                "098f6bcd4621d373cade4e832627b4f6", hex);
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
