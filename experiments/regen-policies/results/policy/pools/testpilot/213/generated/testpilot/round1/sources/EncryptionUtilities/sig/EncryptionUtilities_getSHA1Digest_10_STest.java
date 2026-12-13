package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;

public class EncryptionUtilities_getSHA1Digest_10_STest {

    @Test
    public void testGetSHA1Digest() throws Exception {
        // Obtain two digest instances
        MessageDigest md1 = EncryptionUtilities.getSHA1Digest();
        MessageDigest md2 = EncryptionUtilities.getSHA1Digest();

        // Verify they are not null
        assertNotNull("First MessageDigest should not be null", md1);
        assertNotNull("Second MessageDigest should not be null", md2);

        // Verify they are distinct objects (MessageDigest.getInstance returns a new instance each call)
        assertNotSame("Two calls should return distinct MessageDigest instances", md1, md2);

        // Verify the algorithm name is SHA-1
        assertEquals("Algorithm should be SHA-1", "SHA-1", md1.getAlgorithm());

        // Compute SHA‑1 of a known string and compare with the expected hex value
        byte[] input = "test".getBytes(StandardCharsets.UTF_8);
        byte[] digestBytes = md1.digest(input);
        String actualHex = bytesToHex(digestBytes);
        String expectedHex = "a94a8fe5ccb19ba61c4c0873d391e987982fbbd3";

        assertEquals("SHA‑1 digest of \"test\" does not match expected value", expectedHex, actualHex);
    }

    // Helper method to convert a byte array to a lower‑case hex string
    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(Character.forDigit((b >> 4) & 0xF, 16));
            sb.append(Character.forDigit(b & 0xF, 16));
        }
        return sb.toString();
    }
}
