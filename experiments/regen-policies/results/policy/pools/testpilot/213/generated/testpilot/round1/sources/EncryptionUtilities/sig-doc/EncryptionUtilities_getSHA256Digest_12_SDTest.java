package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import static org.junit.Assert.*;

public class EncryptionUtilities_getSHA256Digest_12_SDTest {

    @Test
    public void testGetSHA256Digest() {
        // Obtain the MessageDigest instance
        MessageDigest md = EncryptionUtilities.getSHA256Digest();

        // Basic sanity checks
        assertNotNull("Digest should not be null", md);
        assertEquals("Algorithm should be SHA-256", "SHA-256", md.getAlgorithm());
        assertEquals("Digest length for SHA-256 should be 32 bytes", 32, md.getDigestLength());

        // Verify that the digest correctly hashes an empty byte array
        byte[] emptyHash = md.digest(new byte[0]);
        String hex = bytesToHex(emptyHash);
        String expectedHex = "e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855";
        assertEquals("SHA-256 hash of empty input does not match expected value", expectedHex, hex);
    }

    // Helper method to convert a byte array to a hex string
    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(String.format("%02x", b & 0xff));
        }
        return sb.toString();
    }
}
