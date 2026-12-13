package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Tests for {@link EncryptionUtilities#getSHA256Digest()}.
 */
public class EncryptionUtilities_getSHA256Digest_12_STest {

    @Test
    public void testGetSHA256Digest() throws NoSuchAlgorithmException {
        // Obtain two separate MessageDigest instances
        MessageDigest md1 = EncryptionUtilities.getSHA256Digest();
        MessageDigest md2 = EncryptionUtilities.getSHA256Digest();

        // Verify that both are non‑null
        assertNotNull("First MessageDigest should not be null", md1);
        assertNotNull("Second MessageDigest should not be null", md2);

        // Verify that they are distinct objects (MessageDigest.getInstance returns a new instance each call)
        assertNotSame("Two calls should return different MessageDigest instances", md1, md2);

        // Verify that the algorithm name is exactly SHA-256
        assertEquals("Algorithm name should be SHA-256", "SHA-256", md1.getAlgorithm());

        // Compute the digest of a known input and compare with the expected SHA‑256 value
        byte[] input = "test".getBytes(); // ASCII bytes of the string "test"
        byte[] actualDigest = md1.digest(input);
        String actualHex = bytesToHex(actualDigest).toUpperCase();

        // Expected SHA‑256 hash of the string "test"
        String expectedHex = "9F86D081884C7D659A2FEAA0C55AD015A3BF4F1B2B0B822CD15D6C15B0F00A08";

        // Use Hamcrest matcher for a clear failure message
        assertThat("SHA‑256 digest of \"test\" should match the known value",
                actualHex, Matchers.equalToIgnoringCase(expectedHex));
    }

    // Helper method to convert a byte array to a hex string
    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }
}
