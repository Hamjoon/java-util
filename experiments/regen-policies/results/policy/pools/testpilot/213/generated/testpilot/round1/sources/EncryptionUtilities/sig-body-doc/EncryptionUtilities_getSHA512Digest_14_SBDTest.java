package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link EncryptionUtilities#getSHA512Digest()}.
 */
public class EncryptionUtilities_getSHA512Digest_14_SBDTest {

    @Test
    public void testGetSHA512Digest() throws Exception {
        // Obtain the MessageDigest instance
        MessageDigest md = EncryptionUtilities.getSHA512Digest();

        // Verify that the instance is not null
        assertNotNull("The MessageDigest instance should not be null", md);

        // Verify that the algorithm name is exactly SHA-512
        assertEquals("The MessageDigest algorithm should be SHA-512", "SHA-512", md.getAlgorithm());

        // Verify that a digest produced by this instance has the correct length (64 bytes)
        byte[] result = md.digest("JUnitTest".getBytes(StandardCharsets.UTF_8));
        assertEquals("SHA-512 digest length should be 64 bytes", 64, result.length);
    }
}
