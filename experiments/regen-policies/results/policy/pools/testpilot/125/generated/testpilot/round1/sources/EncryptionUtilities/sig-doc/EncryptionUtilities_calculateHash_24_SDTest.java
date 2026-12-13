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
        // Arrange: a real MessageDigest (SHA-256) and a sample input
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        byte[] data = "test".getBytes(StandardCharsets.UTF_8);

        // Act: calculate the hash
        String hash = EncryptionUtilities.calculateHash(md, data);

        // Assert: verify the hash matches the known SHA‑256 of "test"
        String expected = "9f86d081884c7d659a2feaa0c55ad015a3bf4f1b2b0b822cd15d6c15b0f00a08";
        assertEquals("Hash should match the known SHA‑256 value", expected, hash);

        // Also verify that a null input returns null (same MessageDigest instance can be reused)
        String nullHash = EncryptionUtilities.calculateHash(md, null);
        assertNull("Hash of null input should be null", nullHash);
    }
}
