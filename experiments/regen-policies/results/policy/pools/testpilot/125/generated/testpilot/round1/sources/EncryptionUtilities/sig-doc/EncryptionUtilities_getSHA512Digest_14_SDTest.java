package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.security.MessageDigest;

/**
 * Tests for {@link EncryptionUtilities#getSHA512Digest()}.
 */
public class EncryptionUtilities_getSHA512Digest_14_SDTest {

    @Test
    public void testGetSHA512Digest() {
        // Obtain the MessageDigest instance
        MessageDigest md = EncryptionUtilities.getSHA512Digest();

        // Verify that the instance is not null
        assertNotNull("The returned MessageDigest should not be null", md);

        // Verify that the algorithm is SHA-512
        assertEquals("Algorithm should be SHA-512", "SHA-512", md.getAlgorithm());

        // Verify the digest length for SHA-512 (64 bytes)
        assertEquals("SHA-512 digest length should be 64 bytes", 64, md.getDigestLength());

        // Verify that a second call returns a distinct instance (not the same object)
        MessageDigest md2 = EncryptionUtilities.getSHA512Digest();
        assertNotSame("Two calls should return distinct MessageDigest instances", md, md2);
    }
}
