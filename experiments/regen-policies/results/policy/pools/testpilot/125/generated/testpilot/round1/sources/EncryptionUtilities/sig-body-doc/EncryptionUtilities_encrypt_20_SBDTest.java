package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link EncryptionUtilities#encrypt(String, String)}.
 */
public class EncryptionUtilities_encrypt_20_SBDTest {

    @Test
    public void testEncrypt() {
        // Normal usage – deterministic output, non‑null, hex only, even length
        String key = "mysecretkey12345"; // 16‑character key → 128‑bit AES
        String content = "Hello World";

        String encrypted1 = EncryptionUtilities.encrypt(key, content);
        String encrypted2 = EncryptionUtilities.encrypt(key, content);

        // Not null and not empty
        assertNotNull("Encryption result should not be null", encrypted1);
        assertFalse("Encryption result should not be empty", encrypted1.isEmpty());

        // Hexadecimal string (lower‑case or upper‑case) and even length
        assertThat("Result should be a hex string", encrypted1, Matchers.matchesPattern("^[0-9a-fA-F]+$"));
        assertEquals("Hex string length should be even", 0, encrypted1.length() % 2);

        // Deterministic – same input yields same output
        assertEquals("Encrypting the same data with the same key must be deterministic", encrypted1, encrypted2);

        // Edge case – null key should result in IllegalStateException
        try {
            EncryptionUtilities.encrypt(null, content);
            fail("Expected IllegalStateException when key is null");
        } catch (IllegalStateException e) {
            // Expected path
            assertNotNull("Cause of IllegalStateException should be present", e.getCause());
        }

        // Edge case – null content should also result in IllegalStateException
        try {
            EncryptionUtilities.encrypt(key, null);
            fail("Expected IllegalStateException when content is null");
        } catch (IllegalStateException e) {
            // Expected path
            assertNotNull("Cause of IllegalStateException should be present", e.getCause());
        }
    }
}
