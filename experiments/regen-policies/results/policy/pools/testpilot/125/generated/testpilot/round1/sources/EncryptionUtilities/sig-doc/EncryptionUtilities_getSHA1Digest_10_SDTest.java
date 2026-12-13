package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import static org.junit.Assert.*;

public class EncryptionUtilities_getSHA1Digest_10_SDTest {

    /**
     * Verifies that {@link EncryptionUtilities#getSHA1Digest()} returns a non‑null
     * {@link MessageDigest} configured for the SHA‑1 algorithm and that it produces
     * the correct digest for a known input.
     */
    @Test
    public void testGetSHA1Digest() throws Exception {
        // Obtain the MessageDigest instance
        MessageDigest md = EncryptionUtilities.getSHA1Digest();

        // Basic sanity checks
        assertNotNull("The returned MessageDigest should not be null", md);
        assertEquals("The MessageDigest algorithm should be SHA-1", "SHA-1", md.getAlgorithm());

        // Compute the SHA‑1 hash of the string "test"
        byte[] input = "test".getBytes("UTF-8");
        byte[] actualDigest = md.digest(input);

        // Expected SHA‑1 hash for "test" (hex string)
        String expectedHex = "a94a8fe5ccb19ba61c4c0873d391e987982fbbd3";

        // Convert the actual digest to a hex string for comparison
        String actualHex = bytesToHex(actualDigest);

        assertEquals("SHA‑1 digest does not match the expected value", expectedHex, actualHex);
    }

    /**
     * Helper method to convert a byte array to a lower‑case hexadecimal string.
     */
    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            // Mask with 0xff to treat the byte as unsigned
            sb.append(String.format("%02x", b & 0xff));
        }
        return sb.toString();
    }
}
