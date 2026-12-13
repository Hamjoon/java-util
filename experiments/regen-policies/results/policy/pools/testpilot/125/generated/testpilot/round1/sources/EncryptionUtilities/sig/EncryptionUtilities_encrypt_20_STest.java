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
        String encryptedWithDifferentKey = EncryptionUtilities.encrypt(key + "X", content);
        String encryptedWithDifferentContent = EncryptionUtilities.encrypt(key, content + "!");

        // Assert
        // Encryption should produce a non‑null result
        assertNotNull("Encryption result should not be null", encrypted1);

        // Encryption should be deterministic for the same key/content pair
        assertEquals("Encrypting the same data with the same key must be deterministic",
                     encrypted1, encrypted2);

        // Changing the key must change the ciphertext
        assertNotEquals("Different keys should produce different ciphertexts",
                        encrypted1, encryptedWithDifferentKey);

        // Changing the content must change the ciphertext
        assertNotEquals("Different content should produce different ciphertexts",
                        encrypted1, encryptedWithDifferentContent);
    }
}
