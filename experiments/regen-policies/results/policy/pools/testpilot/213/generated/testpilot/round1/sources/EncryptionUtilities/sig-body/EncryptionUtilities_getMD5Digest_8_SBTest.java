package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class EncryptionUtilities_getMD5Digest_8_SBTest {

    @Test
    public void testGetMD5Digest() throws NoSuchAlgorithmException {
        // Obtain a MessageDigest instance for MD5
        MessageDigest md1 = EncryptionUtilities.getMD5Digest();
        assertNotNull("MD5 MessageDigest should not be null", md1);
        assertEquals("Algorithm name should be MD5", "MD5", md1.getAlgorithm());

        // Verify that a second call returns a new (independent) instance
        MessageDigest md2 = EncryptionUtilities.getMD5Digest();
        assertNotSame("Two calls should return distinct MessageDigest objects", md1, md2);
        assertEquals("Second instance should also be MD5", "MD5", md2.getAlgorithm());

        // Compute MD5 of a known string and compare with the expected hex value
        String input = "test";
        byte[] expectedBytes = hexStringToByteArray("098f6bcd4621d373cade4e832627b4f6");

        md1.update(input.getBytes());
        byte[] actualBytes = md1.digest();

        assertArrayEquals("MD5 digest of \"test\" should match known value", expectedBytes, actualBytes);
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
