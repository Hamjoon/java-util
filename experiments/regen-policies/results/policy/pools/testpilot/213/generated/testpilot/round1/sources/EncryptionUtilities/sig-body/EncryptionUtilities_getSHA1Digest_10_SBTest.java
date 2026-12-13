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

        // Known SHA‑1 hash for the UTF‑8 string "abc"
        byte[] input = "abc".getBytes(StandardCharsets.UTF_8);
        byte[] actualDigest = md.digest(input);
        byte[] expectedDigest = hexStringToByteArray("a9993e364706816aba3e25717850c26c9cd0d89d");

        assertArrayEquals("Digest of \"abc\" does not match expected SHA‑1 value", expectedDigest, actualDigest);

        // A second call should return a distinct MessageDigest instance
        MessageDigest md2 = EncryptionUtilities.getSHA1Digest();
        assertNotSame("Two calls should not return the same MessageDigest instance", md, md2);
        assertEquals("Second instance should also be SHA-1", "SHA-1", md2.getAlgorithm());

        // Verify the second instance produces the same result
        byte[] actualDigest2 = md2.digest(input);
        assertArrayEquals("Second instance produced a different digest", expectedDigest, actualDigest2);
    }

    /**
     * Utility method to convert a hex string to a byte array.
     */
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
