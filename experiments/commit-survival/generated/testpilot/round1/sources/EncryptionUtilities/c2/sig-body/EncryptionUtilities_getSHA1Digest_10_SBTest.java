package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link EncryptionUtilities#getSHA1Digest()}.
 */
public class EncryptionUtilities_getSHA1Digest_10_SBTest {

    @Test
    public void testGetSHA1Digest() throws Exception {
        // Obtain the SHA‑1 MessageDigest instance
        MessageDigest md = EncryptionUtilities.getSHA1Digest();

        // Basic sanity checks
        assertNotNull("Digest should not be null", md);
        assertEquals("Algorithm name should be SHA-1", "SHA-1", md.getAlgorithm());

        // Compute the SHA‑1 hash of a known string and compare with the expected value
        String input = "test";
        byte[] expected = hexStringToByteArray("a94a8fe5ccb19ba61c4c0873d391e987982fbbd3");

        md.update(input.getBytes(StandardCharsets.UTF_8));
        byte[] actual = md.digest();

        assertArrayEquals("SHA-1 hash of \"test\" does not match expected value", expected, actual);
    }

    // Helper to convert a hex string to a byte array
    private static byte[] hexStringToByteArray(String s) {
        int len = s.length();
        byte[] data = new byte[len / 2];
        for (int i = 0; i < len; i += 2) {
            data[i / 2] = (byte) ((Character.digit(s.charAt(i), 16) << 4)
                                 + Character.digit(s.charAt(i+1), 16));
        }
        return data;
    }
}
