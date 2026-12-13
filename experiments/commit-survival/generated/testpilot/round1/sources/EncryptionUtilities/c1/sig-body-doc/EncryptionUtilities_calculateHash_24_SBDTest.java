package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.nio.charset.StandardCharsets;

public class EncryptionUtilities_calculateHash_24_SBDTest {

    @Test
    public void testCalculateHash() throws NoSuchAlgorithmException {
        // Prepare a MessageDigest instance (SHA-256)
        MessageDigest md = MessageDigest.getInstance("SHA-256");

        // 1. Verify that a null byte array returns null
        assertNull("calculateHash should return null when input bytes are null",
                EncryptionUtilities.calculateHash(md, null));

        // 2. Verify correct hash calculation for a known input
        byte[] data = "test".getBytes(StandardCharsets.UTF_8);

        // Expected hash using a fresh MessageDigest instance
        MessageDigest mdForExpected = MessageDigest.getInstance("SHA-256");
        mdForExpected.update(data);
        String expectedHash = bytesToHex(mdForExpected.digest());

        // Actual hash from the method under test
        String actualHash = EncryptionUtilities.calculateHash(md, data);

        assertEquals("Hash produced by calculateHash does not match expected value",
                expectedHash, actualHash);
    }

    // Helper method to convert a byte array to an upper‑case hex string
    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(String.format("%02X", b));
        }
        return sb.toString();
    }
}
