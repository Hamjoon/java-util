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
        // Arrange
        String key = "mySecretKey12345";          // 16‑character key for AES‑128
        String otherKey = "differentKey1234";     // a different 16‑character key
        String content = "Hello, World!";

        // Act
        String encrypted = EncryptionUtilities.encrypt(key, content);
        String encryptedWithOtherKey = EncryptionUtilities.encrypt(otherKey, content);

        // Assert – basic contract
        assertNotNull("Encrypted value should not be null", encrypted);
        assertFalse("Encrypted value should not be empty", encrypted.isEmpty());

        // Assert – hex format (only 0‑9, a‑f, A‑F)
        assertThat("Encrypted value should be a hex string", encrypted,
                Matchers.matchesPattern("^[0-9A-Fa-f]+$"));

        // Assert – round‑trip decryption (if decrypt is available)
        // The library provides a matching decrypt method; use it to verify correctness.
        String decrypted = EncryptionUtilities.decrypt(key, encrypted);
        assertEquals("Decrypted text should match original content", content, decrypted);

        // Assert – different key produces different ciphertext
        assertNotEquals("Ciphertexts with different keys should differ",
                encrypted, encryptedWithOtherKey);
    }
}
