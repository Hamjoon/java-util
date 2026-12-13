package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class EncryptionUtilities_encrypt_20_SBTest {

    @Test
    public void testEncrypt() {
        // Normal usage – encrypt a simple string with a simple key.
        String key = "testKey12345678"; // 16‑byte key works for AES‑128
        String content = "Hello, World!";
        String encrypted = EncryptionUtilities.encrypt(key, content);

        // The result should be a non‑null, non‑empty Base64‑like string.
        assertNotNull("Encrypted value should not be null", encrypted);
        assertFalse("Encrypted value should not be empty", encrypted.isEmpty());

        // The encrypted string should look like Base64 (only A‑Z, a‑z, 0‑9, +, /, =).
        assertThat("Encrypted value should be Base64‑compatible",
                encrypted, Matchers.matchesPattern("^[A-Za-z0-9+/=]+$"));

        // Edge case – passing a null key should result in an IllegalStateException.
        try {
            EncryptionUtilities.encrypt(null, content);
            fail("Expected IllegalStateException when key is null");
        } catch (IllegalStateException e) {
            // Expected path – verify the cause is a NullPointerException or similar.
            assertNotNull("Cause of IllegalStateException should be present", e.getCause());
        }

        // Edge case – passing a null content should also result in an IllegalStateException.
        try {
            EncryptionUtilities.encrypt(key, null);
            fail("Expected IllegalStateException when content is null");
        } catch (IllegalStateException e) {
            assertNotNull("Cause of IllegalStateException should be present", e.getCause());
        }
    }
}
