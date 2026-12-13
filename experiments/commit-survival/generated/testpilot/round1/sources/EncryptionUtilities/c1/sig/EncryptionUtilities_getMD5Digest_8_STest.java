package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class EncryptionUtilities_getMD5Digest_8_STest {

    @Test
    public void testGetMD5Digest() throws NoSuchAlgorithmException {
        // Obtain two separate MessageDigest instances
        MessageDigest md1 = EncryptionUtilities.getMD5Digest();
        MessageDigest md2 = EncryptionUtilities.getMD5Digest();

        // Basic sanity checks
        assertNotNull("Digest instance should not be null", md1);
        assertNotNull("Digest instance should not be null", md2);
        assertEquals("Algorithm name should be MD5", "MD5", md1.getAlgorithm());
        assertEquals("Algorithm name should be MD5", "MD5", md2.getAlgorithm());
        assertNotSame("Two calls should return distinct MessageDigest objects", md1, md2);

        // Verify that the digest produces the correct MD5 hash for a known input
        String input = "test";
        byte[] expected = hexStringToByteArray("098f6bcd4621d373cade4e832627b4f6");

        md1.update(input.getBytes());
        byte[] actual = md1.digest();

        assertArrayEquals("MD5 hash of \"test\" should match the known value", expected, actual);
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
