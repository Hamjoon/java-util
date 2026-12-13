package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link EncryptionUtilities#getSHA1Digest()}.
 */
public class EncryptionUtilities_getSHA1Digest_10_SBDTest {

    @Test
    public void testGetSHA1Digest() throws Exception {
        // Obtain a SHA‑1 MessageDigest instance
        MessageDigest md1 = EncryptionUtilities.getSHA1Digest();
        assertNotNull("Digest should not be null", md1);
        assertEquals("Algorithm should be SHA-1", "SHA-1", md1.getAlgorithm());

        // A second call should return a new instance (not the same object)
        MessageDigest md2 = EncryptionUtilities.getSHA1Digest();
        assertNotSame("Each call should return a distinct MessageDigest instance", md1, md2);

        // Verify that the digest produces the expected SHA‑1 hash for a known input
        byte[] result = md1.digest("test".getBytes(StandardCharsets.UTF_8));
        String hexResult = bytesToHex(result).toLowerCase();
        String expected = "a94a8fe5ccb19ba61c4c0873d391e987982fbbd3";
        assertEquals("SHA-1 hash of \"test\" should match the known value", expected, hexResult);
    }

    // Helper method to convert a byte array to a hex string
    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(Character.forDigit((b >> 4) & 0xF, 16));
            sb.append(Character.forDigit(b & 0xF, 16));
        }
        return sb.toString();
    }
}
