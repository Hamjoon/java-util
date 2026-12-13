package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link EncryptionUtilities#encrypt(String, String)}.
 */
public class EncryptionUtilities_encrypt_20_SDTest {

    @Test
    public void testEncrypt() {
        // Arrange
        String key1 = "mySecretKey12345";          // 16‑character key (AES‑128)
        String key2 = "anotherSecretKey!";         // a different key
        String content = "Hello World! This is a test.";

        // Act
        String encrypted1a = EncryptionUtilities.encrypt(key1, content);
        String encrypted1b = EncryptionUtilities.encrypt(key1, content);
        String encrypted2 = EncryptionUtilities.encrypt(key2, content);

        // Assert – deterministic output for same key/content
        assertNotNull("Encryption result must not be null", encrypted1a);
        assertEquals("Encrypting the same data with the same key must be deterministic",
                     encrypted1a, encrypted1b);

        // Assert – result is a hex string (even length, only 0‑9A‑F)
        assertThat("Encrypted string must be hex characters",
                   encrypted1a, Matchers.matchesPattern("^[0-9A-Fa-f]+$"));
        assertEquals("Hex string length must be even",
                     0, encrypted1a.length() % 2);

        // Assert – different key yields different ciphertext
        assertNotEquals("Different keys should produce different ciphertexts",
                        encrypted1a, encrypted2);
    }
}
