package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link EncryptionUtilities#getSHA256Digest()}.
 */
public class EncryptionUtilities_getSHA256Digest_12_SBTest {

    @Test
    public void testGetSHA256Digest() throws Exception {
        // Obtain two separate MessageDigest instances
        MessageDigest md1 = EncryptionUtilities.getSHA256Digest();
        MessageDigest md2 = EncryptionUtilities.getSHA256Digest();

        // Basic sanity checks
        assertNotNull("Digest instance should not be null", md1);
        assertNotNull("Second digest instance should not be null", md2);
        assertEquals("Algorithm name must be SHA-256", "SHA-256", md1.getAlgorithm());
        assertEquals("Algorithm name must be SHA-256", "SHA-256", md2.getAlgorithm());
        assertNotSame("Two calls should return distinct MessageDigest objects", md1, md2);

        // Compute digest of a known string and compare with the expected SHA‑256 value
        String input = "test";
        byte[] expected = hexStringToByteArray(
                "9f86d081884c7d659a2feaa0c55ad015a3bf4f1b2b0b822cd15d6c15b0f00a08");

        md1.update(input.getBytes(StandardCharsets.UTF_8));
        byte[] actual = md1.digest();

        assertArrayEquals("SHA‑256 digest of \"test\" does not match expected value", expected, actual);

        // Verify that the second digest produces the same result (independent instance)
        md2.update(input.getBytes(StandardCharsets.UTF_8));
        byte[] actual2 = md2.digest();
        assertArrayEquals("Second SHA‑256 digest instance produced a different result", expected, actual2);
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
