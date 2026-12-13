package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class EncryptionUtilities_getSHA1Digest_10_STest {

    @Test
    public void testGetSHA1Digest() throws NoSuchAlgorithmException {
        // Obtain two digest instances
        MessageDigest md1 = EncryptionUtilities.getSHA1Digest();
        MessageDigest md2 = EncryptionUtilities.getSHA1Digest();

        // Basic sanity checks
        assertNotNull("Digest instance should not be null", md1);
        assertNotNull("Second digest instance should not be null", md2);
        assertEquals("Algorithm name should be SHA-1", "SHA-1", md1.getAlgorithm());
        assertEquals("Algorithm name should be SHA-1", "SHA-1", md2.getAlgorithm());
        assertNotSame("Two calls should return distinct MessageDigest objects", md1, md2);

        // Verify that the digest produces the correct SHA‑1 hash for a known input
        String input = "test";
        byte[] expected = hexStringToByteArray("a94a8fe5ccb19ba61c4c0873d391e987982fbbd3");

        md1.update(input.getBytes());
        byte[] actual = md1.digest();

        assertArrayEquals("SHA‑1 digest of \"test\" does not match expected value", expected, actual);
    }

    // Helper to convert a hex string to a byte array
    private static byte[] hexStringToByteArray(String s) {
        int len = s.length();
        if (len % 2 != 0) {
            throw new IllegalArgumentException("Hex string must have even length");
        }
        byte[] data = new byte[len / 2];
        for (int i = 0; i < len; i += 2) {
            int hi = Character.digit(s.charAt(i), 16);
            int lo = Character.digit(s.charAt(i + 1), 16);
            if (hi == -1 || lo == -1) {
                throw new IllegalArgumentException("Invalid hex character in: " + s);
            }
            data[i / 2] = (byte) ((hi << 4) + lo);
        }
        return data;
    }
}
