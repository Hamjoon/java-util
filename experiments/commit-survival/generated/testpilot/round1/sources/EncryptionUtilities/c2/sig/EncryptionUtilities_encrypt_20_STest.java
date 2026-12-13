package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class EncryptionUtilities_encrypt_20_STest {

    @Test
    public void testEncrypt() {
        // Arrange
        String key = "mySecretKey";
        String content = "Hello World!";

        // Act
        String encrypted1 = EncryptionUtilities.encrypt(key, content);
        String encrypted2 = EncryptionUtilities.encrypt(key, content);

        // Assert – same key & content yields identical ciphertext
        assertNotNull("Encryption result should not be null", encrypted1);
        assertEquals("Encrypting the same data with the same key must be deterministic",
                     encrypted1, encrypted2);

        // Different key should produce a different ciphertext
        String otherKey = "otherSecretKey";
        String encryptedWithOtherKey = EncryptionUtilities.encrypt(otherKey, content);
        assertNotEquals("Different keys should produce different ciphertexts",
                        encrypted1, encryptedWithOtherKey);

        // Different content should produce a different ciphertext
        String otherContent = "Goodbye World!";
        String encryptedWithOtherContent = EncryptionUtilities.encrypt(key, otherContent);
        assertNotEquals("Different content should produce different ciphertexts",
                        encrypted1, encryptedWithOtherContent);
    }
}
