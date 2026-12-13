package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class EncryptionUtilities_decrypt_22_SBDTest {

    @Test
    public void testDecrypt() {
        // Arrange
        String key = "mySecretKey12345";
        String plainText = "Hello World!";

        // Act – encrypt then decrypt with the same key
        String encryptedHex = EncryptionUtilities.encrypt(key, plainText);
        String decryptedText = EncryptionUtilities.decrypt(key, encryptedHex);

        // Assert – round‑trip yields the original text
        assertEquals("Decrypted text should match original", plainText, decryptedText);

        // Act & Assert – using a wrong key must result in IllegalStateException
        try {
            EncryptionUtilities.decrypt("wrongKey", encryptedHex);
            fail("Expected IllegalStateException when decrypting with an incorrect key");
        } catch (IllegalStateException e) {
            // Expected exception – optionally verify the cause message
            assertNotNull(e.getCause());
        }
    }
}
