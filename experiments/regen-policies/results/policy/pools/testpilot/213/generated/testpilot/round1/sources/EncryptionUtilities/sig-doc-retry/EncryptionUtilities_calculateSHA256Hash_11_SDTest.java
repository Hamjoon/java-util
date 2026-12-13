package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

public class EncryptionUtilities_calculateSHA256Hash_11_SDTest {

    @Test
    public void testCalculateSHA256Hash() {
        // Test a known input string
        byte[] helloBytes = "hello".getBytes(StandardCharsets.UTF_8);
        String expectedHash = "2cf24dba5fb0a30e26e83b2ac5b9e29e1b161e5c1fa7425e73043362938b9824";

        String actualHash = EncryptionUtilities.calculateSHA256Hash(helloBytes);
        // The implementation may return the hash in upper‑case; compare case‑insensitively
        assertEquals("SHA-256 hash of \"hello\" should match the known value (case‑insensitive)",
                expectedHash.toLowerCase(),
                actualHash == null ? null : actualHash.toLowerCase());

        // Test null input handling
        assertNull("SHA-256 hash of null should be null",
                EncryptionUtilities.calculateSHA256Hash(null));
    }
}
