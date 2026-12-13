package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class EncryptionUtilities_decrypt_22_SDTest {

    @Test
    public void testDecrypt() throws Exception {
        // Arrange
        String key = "testKey123";
        String original = "The quick brown fox jumps over the lazy dog.";

        // Act – first encrypt the original text using the same utility (assumes encrypt exists)
        String encryptedHex = EncryptionUtilities.encrypt(key, original);
        String decrypted = EncryptionUtilities.decrypt(key, encryptedHex);

        // Assert
        assertEquals("Decrypted text should match the original plaintext", original, decrypted);
    }
}
