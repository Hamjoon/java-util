package com.cedarsoftware.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;

public class EncryptionUtilities_getSHA1Digest_10_STest {

    @Test
    public void testGetSHA1Digest() throws Exception {
        // Obtain a SHA‑1 MessageDigest from the utility class
        MessageDigest md = EncryptionUtilities.getSHA1Digest();
        assertNotNull("Digest should not be null", md);
        assertEquals("Algorithm should be SHA-1", "SHA-1", md.getAlgorithm());

        // Compute the SHA‑1 hash of the string "abc"
        byte[] input = "abc".getBytes(StandardCharsets.UTF_8);
        byte[] digest = md.digest(input);

        // Convert the resulting byte array to a hex string
        StringBuilder sb = new StringBuilder();
        for (byte b : digest) {
            sb.append(String.format("%02x", b));
        }
        String hex = sb.toString();

        // Verify the known SHA‑1 hash for "abc"
        assertEquals("a9993e364706816aba3e25717850c26c9cd0d89d", hex);

        // Ensure that a second call returns a distinct MessageDigest instance
        MessageDigest md2 = EncryptionUtilities.getSHA1Digest();
        assertNotSame("Each call should return a new MessageDigest instance", md, md2);
        assertEquals("Algorithm of second instance should also be SHA-1", "SHA-1", md2.getAlgorithm());

        // The second instance must produce the same digest for the same input
        byte[] digest2 = md2.digest(input);
        assertArrayEquals("Both digests should be identical", digest, digest2);
    }
}
