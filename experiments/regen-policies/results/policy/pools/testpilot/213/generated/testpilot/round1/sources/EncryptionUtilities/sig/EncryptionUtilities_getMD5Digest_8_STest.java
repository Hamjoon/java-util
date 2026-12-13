package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link EncryptionUtilities#getMD5Digest()}.
 */
public class EncryptionUtilities_getMD5Digest_8_STest {

    @Test
    public void testGetMD5Digest() throws Exception {
        // Obtain a MessageDigest instance for MD5
        MessageDigest md = EncryptionUtilities.getMD5Digest();
        assertNotNull("Digest should not be null", md);
        assertEquals("Algorithm should be MD5", "MD5", md.getAlgorithm());

        // Compute the MD5 hash of a known string and compare with the expected value
        byte[] input = "hello".getBytes(StandardCharsets.UTF_8);
        byte[] actualDigest = md.digest(input);
        String actualHex = toHex(actualDigest);
        String expectedHex = "5d41402abc4b2a76b9719d911017c592"; // MD5("hello")
        assertEquals("MD5 digest does not match expected value", expectedHex, actualHex);

        // Verify that a subsequent call returns a fresh, independent MessageDigest instance
        MessageDigest md2 = EncryptionUtilities.getMD5Digest();
        assertNotSame("Each call should return a new MessageDigest instance", md, md2);
        // The new instance must also produce the same correct digest
        byte[] actualDigest2 = md2.digest(input);
        assertEquals("Second MD5 digest does not match expected value", expectedHex, toHex(actualDigest2));
    }

    /** Helper to convert a byte array to a lower‑case hex string. */
    private static String toHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(String.format("%02x", b & 0xff));
        }
        return sb.toString();
    }
}
