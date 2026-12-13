package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class EncryptionUtilities_encrypt_20_SDTest {

    @Test
    public void testEncrypt() {
        // Arrange
        String key = "mySecretKey12345";          // 16‑character key for AES‑128
        String content = "Hello World!";

        // Act
        String encrypted = EncryptionUtilities.encrypt(key, content);
        String encryptedAgain = EncryptionUtilities.encrypt(key, content);
        String encryptedWithOtherKey = EncryptionUtilities.encrypt("differentKey1234", content);

        // Assert – basic contract
        assertNotNull("Encrypted string should not be null", encrypted);
        assertFalse("Encrypted string should not be empty", encrypted.isEmpty());

        // Assert – must be a hexadecimal representation
        assertTrue("Encrypted string should be hex", encrypted.matches("[0-9a-fA-F]+"));

        // Assert – deterministic for same key/content
        assertEquals("Encrypting the same content with the same key must be deterministic",
                     encrypted, encryptedAgain);

        // Assert – different key produces different ciphertext
        assertNotEquals("Different keys should produce different ciphertexts",
                        encrypted, encryptedWithOtherKey);
    }
}
