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
        // EncryptionUtilities returns the hash in upper‑case hexadecimal,
        // so the expected value is also expressed in upper case.
        String expected = "9F86D081884C7D659A2FEAA0C55AD015A3BF4F1B2B0B822CD15D6C15B0F00A08";
        assertEquals("Hash should match the known SHA‑256 value", expected, hash);

        // Also verify that a null input returns null (same MessageDigest instance can be reused)
        String nullHash = EncryptionUtilities.calculateHash(md, null);
        assertNull("Hash of null input should be null", nullHash);
    }
}
