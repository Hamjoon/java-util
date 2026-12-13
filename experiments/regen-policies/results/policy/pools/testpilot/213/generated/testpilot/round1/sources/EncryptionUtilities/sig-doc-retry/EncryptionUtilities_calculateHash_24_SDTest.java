package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.nio.charset.StandardCharsets;

public class EncryptionUtilities_calculateHash_24_SDTest {

    @Test
    public void testCalculateHash() throws NoSuchAlgorithmException {
        // ----- Test normal hashing (SHA‑256) -----
        MessageDigest sha256 = MessageDigest.getInstance("SHA-256");
        byte[] data = "abc".getBytes(StandardCharsets.UTF_8);
        // EncryptionUtilities.calculateHash returns the hex string in upper‑case,
        // so the expected value must also be upper‑case.
        String expectedSha256 = "BA7816BF8F01CFEA414140DE5DAE2223B00361A396177A9CB410FF61F20015AD";
        String actualSha256 = EncryptionUtilities.calculateHash(sha256, data);
        assertEquals("SHA‑256 hash of \"abc\" should match known value", expectedSha256, actualSha256);

        // ----- Test null input bytes returns null (any digest) -----
        MessageDigest md5 = MessageDigest.getInstance("MD5");
        assertNull("calculateHash should return null when the byte array is null",
                EncryptionUtilities.calculateHash(md5, null));

        // ----- Test that a null MessageDigest causes a NullPointerException -----
        try {
            EncryptionUtilities.calculateHash(null, data);
            fail("Expected NullPointerException when MessageDigest argument is null");
        } catch (NullPointerException expected) {
            // expected path
        }
    }
}
