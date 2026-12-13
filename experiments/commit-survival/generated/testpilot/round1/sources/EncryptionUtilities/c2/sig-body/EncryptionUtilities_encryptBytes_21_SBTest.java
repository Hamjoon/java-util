package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link EncryptionUtilities#encryptBytes(String, byte[])}.
 */
public class EncryptionUtilities_encryptBytes_21_SBTest {

    @Test
    public void testEncryptBytes() {
        // Use a 16‑character key so that AES‑128 can be created without errors.
        String key = "testKey12345678";
        byte[] content = "The quick brown fox jumps over the lazy dog".getBytes(StandardCharsets.UTF_8);

        // Encrypt the same content twice with the same key.
        String encrypted1 = EncryptionUtilities.encryptBytes(key, content);
        String encrypted2 = EncryptionUtilities.encryptBytes(key, content);

        // The method must never return null.
        assertNotNull("Encryption result should not be null", encrypted1);

        // Encryption should be deterministic for the same key/content pair
        // (the implementation uses a fixed IV/ECB mode, so the output must be identical).
        assertEquals("Encrypting the same data with the same key should yield identical results",
                     encrypted1, encrypted2);

        // The result is expected to be a Base64‑encoded string.
        // Verify that it only contains Base64 characters.
        assertThat("Result should be Base64‑encoded",
                   encrypted1, Matchers.matchesPattern("^[A-Za-z0-9+/=]+$"));
    }
}
