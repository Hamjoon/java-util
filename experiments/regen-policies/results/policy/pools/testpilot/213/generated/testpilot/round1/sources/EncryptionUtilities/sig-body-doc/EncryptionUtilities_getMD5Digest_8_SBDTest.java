package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import java.security.MessageDigest;
import static org.junit.Assert.*;

public class EncryptionUtilities_getMD5Digest_8_SBDTest {

    @Test
    public void testGetMD5Digest() {
        // Obtain the MD5 MessageDigest instance
        MessageDigest md = EncryptionUtilities.getMD5Digest();

        // Basic sanity checks
        assertNotNull("The returned MessageDigest should not be null", md);
        assertEquals("The MessageDigest algorithm should be MD5", "MD5", md.getAlgorithm());

        // Verify that the digest produces the correct MD5 hash for an empty byte array
        // Known MD5 hash for an empty input: d41d8cd98f00b204e9800998ecf8427e
        byte[] expected = new byte[] {
                (byte)0xd4, (byte)0x1d, (byte)0x8c, (byte)0xd9,
                (byte)0x8f, (byte)0x00, (byte)0xb2, (byte)0x04,
                (byte)0xe9, (byte)0x80, (byte)0x09, (byte)0x98,
                (byte)0xec, (byte)0xf8, (byte)0x42, (byte)0x7e
        };
        byte[] actual = md.digest(); // digest of zero‑length input
        assertArrayEquals("MD5 digest of empty input should match the known value", expected, actual);
    }
}
