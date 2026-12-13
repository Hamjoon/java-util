package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class EncryptionUtilities_calculateSHA256Hash_11_SBDUTest {

    @Test
    public void testCalculateSHA256Hash() {
        // Test known input
        byte[] helloBytes = "hello".getBytes(java.nio.charset.StandardCharsets.UTF_8);
        String expectedHash = "2cf24dba5fb0a30e26e83b2ac5b9e29e1b161e5c1fa7425e73043362938b9824";

        String actualHash = EncryptionUtilities.calculateSHA256Hash(helloBytes);
        // The implementation may return the hash in upper‑case; compare case‑insensitively
        assertEquals("SHA-256 hash of \"hello\" should match expected value (case‑insensitive)",
                expectedHash.toLowerCase(),
                actualHash == null ? null : actualHash.toLowerCase());

        // Test null input returns null
        assertNull("SHA-256 hash of null should be null",
                EncryptionUtilities.calculateSHA256Hash(null));
    }
}
