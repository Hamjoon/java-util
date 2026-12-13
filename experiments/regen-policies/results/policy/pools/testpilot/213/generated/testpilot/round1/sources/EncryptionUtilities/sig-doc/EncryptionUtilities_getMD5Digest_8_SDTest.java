package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;

public class EncryptionUtilities_getMD5Digest_8_SDTest {

    @Test
    public void testGetMD5Digest() throws Exception {
        // Obtain the MD5 MessageDigest from the utility class
        MessageDigest md = EncryptionUtilities.getMD5Digest();

        // Verify that the instance is not null and is configured for MD5
        assertNotNull("MessageDigest should not be null", md);
        assertEquals("Algorithm should be MD5", "MD5", md.getAlgorithm());

        // Compute the MD5 hash of a known string and compare with the expected value
        byte[] result = md.digest("test".getBytes(StandardCharsets.UTF_8));

        // Convert the byte array to a hex string
        StringBuilder hex = new StringBuilder(result.length * 2);
        for (byte b : result) {
            hex.append(String.format("%02x", b));
        }

        // Expected MD5 for the string "test"
        String expected = "098f6bcd4621d373cade4e832627b4f6";

        assertEquals("MD5 digest does not match expected value", expected, hex.toString());
    }
}
