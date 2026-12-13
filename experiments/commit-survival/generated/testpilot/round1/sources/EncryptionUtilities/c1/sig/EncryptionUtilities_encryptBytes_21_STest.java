package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link EncryptionUtilities#encryptBytes(String, byte[])}.
 * The test verifies that encryption produces a non‑null, non‑empty string
 * and that the corresponding decryption returns the original byte array.
 */
public class EncryptionUtilities_encryptBytes_21_STest {

    @Test
    public void testEncryptBytes() {
        // Arrange
        String key = "testKey123";
        byte[] original = "Hello World".getBytes(StandardCharsets.UTF_8);

        // Act
        String encrypted = EncryptionUtilities.encryptBytes(key, original);

        // Assert – encryption result must be a non‑null, non‑empty string
        assertNotNull("Encrypted string should not be null", encrypted);
        assertFalse("Encrypted string should not be empty", encrypted.isEmpty());

        // Round‑trip: decrypt the encrypted string and verify it matches the original bytes
        byte[] decrypted = EncryptionUtilities.decryptBytes(key, encrypted);
        assertArrayEquals("Decrypted bytes should match the original content", original, decrypted);
    }
}
