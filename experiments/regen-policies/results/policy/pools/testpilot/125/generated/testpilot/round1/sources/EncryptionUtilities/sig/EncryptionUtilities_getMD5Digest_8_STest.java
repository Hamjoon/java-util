package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link EncryptionUtilities#getMD5Digest()}.
 */
public class EncryptionUtilities_getMD5Digest_8_STest {

    @Test
    public void testGetMD5Digest() throws NoSuchAlgorithmException {
        // Obtain two separate MessageDigest instances
        MessageDigest md1 = EncryptionUtilities.getMD5Digest();
        MessageDigest md2 = EncryptionUtilities.getMD5Digest();

        // Verify that the instances are not null
        assertNotNull("First MessageDigest should not be null", md1);
        assertNotNull("Second MessageDigest should not be null", md2);

        // Verify that they are distinct objects (the utility should return a new instance each call)
        assertNotSame("Two calls should return distinct MessageDigest instances", md1, md2);

        // Verify that the algorithm name is MD5
        assertEquals("Algorithm should be MD5", "MD5", md1.getAlgorithm());
        assertEquals("Algorithm should be MD5", "MD5", md2.getAlgorithm());

        // Compute MD5 of a known string and compare with the expected hex value
        String input = "hello";
        byte[] expectedBytes = hexStringToByteArray("5d41402abc4b2a76b9719d911017c592");
        byte[] actualBytes = md1.digest(input.getBytes(StandardCharsets.UTF_8));

        assertArrayEquals("MD5 digest of \"hello\" should match the known value", expectedBytes, actualBytes);
    }

    /**
     * Helper method to convert a hex string to a byte array.
     */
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
