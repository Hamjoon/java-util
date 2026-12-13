package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.security.MessageDigest;

public class EncryptionUtilities_getSHA512Digest_14_SBTest {

    @Test
    public void testGetSHA512Digest() {
        // Obtain a MessageDigest instance for SHA‑512
        MessageDigest md = EncryptionUtilities.getSHA512Digest();
        assertNotNull("Digest should not be null", md);
        assertEquals("Algorithm name should be SHA-512", "SHA-512", md.getAlgorithm());

        // Verify that the digest length matches SHA‑512 (64 bytes)
        byte[] emptyDigest = md.digest();
        assertEquals("SHA-512 digest length must be 64 bytes", 64, emptyDigest.length);

        // Ensure a new instance is returned on each call (no shared mutable state)
        MessageDigest md2 = EncryptionUtilities.getSHA512Digest();
        assertNotNull("Second digest should not be null", md2);
        assertNotSame("Each call should return a distinct MessageDigest instance", md, md2);
        assertEquals("Second instance must also be SHA-512", "SHA-512", md2.getAlgorithm());
    }
}
