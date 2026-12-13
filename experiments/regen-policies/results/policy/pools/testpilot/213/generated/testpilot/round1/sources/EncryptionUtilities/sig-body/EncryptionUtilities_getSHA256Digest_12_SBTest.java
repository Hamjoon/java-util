package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import java.security.MessageDigest;
import static org.junit.Assert.*;

public class EncryptionUtilities_getSHA256Digest_12_SBTest {

    @Test
    public void testGetSHA256Digest() throws Exception {
        // Obtain two separate MessageDigest instances
        MessageDigest md1 = EncryptionUtilities.getSHA256Digest();
        MessageDigest md2 = EncryptionUtilities.getSHA256Digest();

        // Basic sanity checks
        assertNotNull("Digest instance should not be null", md1);
        assertNotNull("Digest instance should not be null", md2);
        assertEquals("Algorithm name must be SHA-256", "SHA-256", md1.getAlgorithm());
        assertEquals("Algorithm name must be SHA-256", "SHA-256", md2.getAlgorithm());
        assertNotSame("Two calls should return distinct MessageDigest objects", md1, md2);

        // Verify that the digest produces the correct SHA‑256 hash for a known input
        byte[] input = "test".getBytes("UTF-8");
        byte[] expected = hexStringToByteArray(
                "9F86D081884C7D659A2FEAA0C55AD015A3BF4F1B2B0B822CD15D6C15B0F00A08");

        byte[] actual = md1.digest(input);
        assertArrayEquals("SHA‑256 hash of \"test\" does not match expected value", expected, actual);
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
