package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;

import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class EncryptionUtilities_calculateSHA256Hash_11_SBDTest {

    @Test
    public void testCalculateSHA256Hash() {
        // Test known input "hello"
        byte[] helloBytes = "hello".getBytes(StandardCharsets.UTF_8);
        String helloHash = EncryptionUtilities.calculateSHA256Hash(helloBytes);
        // The implementation returns the hash in upper‑case; compare case‑insensitively
        assertEquals(
                "2cf24dba5fb0a30e26e83b2ac5b9e29e1b161e5c1fa7425e73043362938b9824",
                helloHash.toLowerCase()
        );

        // Test empty array (should match SHA‑256 of empty string)
        byte[] empty = new byte[0];
        String emptyHash = EncryptionUtilities.calculateSHA256Hash(empty);
        assertEquals(
                "e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855",
                emptyHash.toLowerCase()
        );

        // Test null input (should return null)
        assertNull(EncryptionUtilities.calculateSHA256Hash(null));
    }
}
