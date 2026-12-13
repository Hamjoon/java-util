package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class EncryptionUtilities_decrypt_22_SBDTest {

    @Test
    public void testDecrypt() {
        // Arrange – a known key and plain text
        String key = "mySecretKey12345";
        String plainText = "Hello, World!";

        // Act – encrypt the plain text, then decrypt it back
        String encryptedHex = EncryptionUtilities.encrypt(key, plainText);
        String decrypted = EncryptionUtilities.decrypt(key, encryptedHex);

        // Assert – the decrypted value must equal the original plain text
        assertEquals("Decrypted text should match the original", plainText, decrypted);

        // -----------------------------------------------------------------
        // Additional negative tests in the same method (still a single @Test)
        // -----------------------------------------------------------------

        // 1. Invalid hexadecimal string should cause IllegalStateException
        try {
            EncryptionUtilities.decrypt(key, "ZZZZ");
            fail("Expected IllegalStateException for malformed hex string");
        } catch (IllegalStateException ignored) {
            // expected path
        }

        // 2. Using a wrong key should also result in IllegalStateException
        String wrongKey = "wrongSecretKey12";
        try {
            EncryptionUtilities.decrypt(wrongKey, encryptedHex);
            fail("Expected IllegalStateException for decryption with wrong key");
        } catch (IllegalStateException ignored) {
            // expected path
        }
    }
}
