package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link EncryptionUtilities#encryptBytes(String, byte[])}.
 */
public class EncryptionUtilities_encryptBytes_21_STest {

    @Test
    public void testEncryptBytes() {
        // Arrange
        String key = "testKey";
        byte[] content = "Hello World".getBytes(StandardCharsets.UTF_8);
        String differentKey = "anotherKey";

        // Act
        String encrypted1 = EncryptionUtilities.encryptBytes(key, content);
        String encrypted2 = EncryptionUtilities.encryptBytes(key, content);
        String encryptedWithDifferentKey = EncryptionUtilities.encryptBytes(differentKey, content);

        // Assert
        // Result should never be null or empty
        assertNotNull("Encryption result should not be null", encrypted1);
        assertFalse("Encryption result should not be empty", encrypted1.isEmpty());

        // Encryption with the same key and same content must be deterministic
        assertEquals("Encrypting the same content with the same key should produce identical output",
                     encrypted1, encrypted2);

        // Different keys should produce different ciphertexts
        assertNotEquals("Encrypting with a different key should produce different output",
                        encrypted1, encryptedWithDifferentKey);

        // The output appears to be Base64‑encoded (length is a multiple of 4)
        assertEquals("Base64 encoded string length should be a multiple of 4",
                     0, encrypted1.length() % 4);
    }
}
