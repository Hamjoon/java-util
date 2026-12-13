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
        String key = "testKey123";
        byte[] original = "Hello World".getBytes(StandardCharsets.UTF_8);
        byte[] other   = "Different".getBytes(StandardCharsets.UTF_8);

        // Act
        String encrypted1 = EncryptionUtilities.encryptBytes(key, original);
        String encrypted2 = EncryptionUtilities.encryptBytes(key, original);
        String encryptedOther = EncryptionUtilities.encryptBytes(key, other);

        // Assert
        // The method should never return null.
        assertNotNull("Encryption result must not be null", encrypted1);
        assertNotNull("Encryption result must not be null", encrypted2);
        assertNotNull("Encryption result must not be null", encryptedOther);

        // The result should be a non‑empty string.
        assertFalse("Encryption result must not be empty", encrypted1.isEmpty());

        // Encryption with the same key and same content must be deterministic.
        assertEquals("Encrypting the same data with the same key must yield the same result",
                     encrypted1, encrypted2);

        // Different content should produce a different encrypted string.
        assertNotEquals("Different data should not produce the same encrypted output",
                        encrypted1, encryptedOther);
    }
}
