package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.security.MessageDigest;

public class EncryptionUtilities_getSHA1Digest_10_SBDTest {

    @Test
    public void testGetSHA1Digest() throws Exception {
        // Obtain the SHA‑1 MessageDigest instance
        MessageDigest md = EncryptionUtilities.getSHA1Digest();

        // Basic sanity checks
        assertNotNull("Digest should not be null", md);
        assertEquals("Algorithm should be SHA-1", "SHA-1", md.getAlgorithm());
        // SHA‑1 produces a 160‑bit (20‑byte) digest
        assertEquals("Digest length should be 20 bytes", 20, md.getDigestLength());

        // Verify a known hash: SHA‑1 of an empty byte array
        byte[] emptyHash = md.digest(new byte[0]);
        byte[] expected = hexStringToByteArray("da39a3ee5e6b4b0d3255bfef95601890afd80709");
        assertArrayEquals("SHA‑1 of empty input should match the known value", expected, emptyHash);
    }

    // Helper to convert a hex string to a byte array
    private static byte[] hexStringToByteArray(String s) {
        int len = s.length();
        byte[] data = new byte[len / 2];
        for (int i = 0; i < len; i += 2) {
            data[i / 2] = (byte) ((Character.digit(s.charAt(i), 16) << 4)
                                 + Character.digit(s.charAt(i + 1), 16));
        }
        return data;
    }
}
