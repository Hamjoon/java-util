package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link EncryptionUtilities#decryptBytes(String, String)}.
 */
public class EncryptionUtilities_decryptBytes_23_SDTest {

    @Test
    public void testDecryptBytes() {
        // Arrange
        String key = "mySecretKey";
        byte[] original = "Test data 123!".getBytes(StandardCharsets.UTF_8);

        // Act
        String encryptedHex = EncryptionUtilities.encryptBytes(key, original);
        assertNotNull("Encryption should produce a non‑null hex string", encryptedHex);

        byte[] decrypted = EncryptionUtilities.decryptBytes(key, encryptedHex);

        // Assert
        assertArrayEquals("Decrypted bytes must match the original input", original, decrypted);
    }
}
