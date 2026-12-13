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
        String key = "mySecretKey";
        byte[] content = "Hello World".getBytes(StandardCharsets.UTF_8);

        // Act
        String encrypted1 = EncryptionUtilities.encryptBytes(key, content);
        String encrypted2 = EncryptionUtilities.encryptBytes(key, content);
        String encryptedWithOtherKey = EncryptionUtilities.encryptBytes("otherKey", content);
        String encryptedEmptyContent = EncryptionUtilities.encryptBytes(key, new byte[0]);

        // Assert
        // Result should never be null or empty for non‑empty input
        assertNotNull("Encryption result should not be null", encrypted1);
        assertFalse("Encryption result should not be empty", encrypted1.isEmpty());

        // Same key and same content must produce the same ciphertext (deterministic)
        assertEquals("Encrypting the same content with the same key must be deterministic",
                     encrypted1, encrypted2);

        // Different key must produce a different ciphertext
        assertNotEquals("Different keys should produce different ciphertexts",
                        encrypted1, encryptedWithOtherKey);

        // Empty content should still produce a non‑null, possibly empty string (implementation‑dependent)
        // We only assert that the method does not throw and returns a non‑null value.
        assertNotNull("Encryption of empty content should not be null", encryptedEmptyContent);
    }
}
