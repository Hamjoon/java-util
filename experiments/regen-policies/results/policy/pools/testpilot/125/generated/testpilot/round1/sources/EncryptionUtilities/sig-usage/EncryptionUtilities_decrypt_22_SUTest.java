package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class EncryptionUtilities_decrypt_22_SUTest {

    @Test
    public void testDecrypt() {
        // Arrange
        String key = "mySecretKey";
        String original = "Sensitive data with numbers 12345!@#";

        // Act
        String encrypted = EncryptionUtilities.encrypt(key, original);
        assertNotNull("Encryption should produce a non‑null result", encrypted);

        String decrypted = EncryptionUtilities.decrypt(key, encrypted);

        // Assert
        assertEquals("Decrypted text should match the original", original, decrypted);
    }
}
