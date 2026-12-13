package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

public class EncryptionUtilities_decryptBytes_23_SUTest {

    @Test
    public void testDecryptBytes() {
        // Arrange
        String password = "mySecretPassword";
        byte[] originalBytes = "Hello, World!".getBytes(StandardCharsets.UTF_8);

        // Act
        String encryptedHex = EncryptionUtilities.encryptBytes(password, originalBytes);
        assertNotNull("Encryption should produce a non‑null hex string", encryptedHex);

        byte[] decryptedBytes = EncryptionUtilities.decryptBytes(password, encryptedHex);

        // Assert
        assertArrayEquals("Decrypted bytes must match the original input", originalBytes, decryptedBytes);
    }
}
