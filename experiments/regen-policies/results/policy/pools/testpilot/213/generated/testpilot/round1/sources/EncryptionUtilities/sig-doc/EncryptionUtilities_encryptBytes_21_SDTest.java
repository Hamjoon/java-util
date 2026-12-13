package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link EncryptionUtilities#encryptBytes(String, byte[])}.
 */
public class EncryptionUtilities_encryptBytes_21_SDTest {

    @Test
    public void testEncryptBytes() {
        // Arrange
        String key = "MySecretKey12345";               // 16‑character key → 128‑bit AES key
        byte[] original = "The quick brown fox".getBytes(StandardCharsets.UTF_8);

        // Act
        String encryptedHex = EncryptionUtilities.encryptBytes(key, original);

        // Assert – basic sanity checks on the returned value
        assertNotNull("Encrypted string must not be null", encryptedHex);
        assertFalse("Encrypted string must not be empty", encryptedHex.isEmpty());
        // Hex string length must be even (two characters per byte)
        assertEquals("Hex string length must be even", 0, encryptedHex.length() % 2);

        // Round‑trip: decrypt the hex string and verify we get the original bytes back
        byte[] decrypted = EncryptionUtilities.decryptBytes(key, encryptedHex);
        assertArrayEquals("Decrypted bytes must match the original input", original, decrypted);
    }
}
