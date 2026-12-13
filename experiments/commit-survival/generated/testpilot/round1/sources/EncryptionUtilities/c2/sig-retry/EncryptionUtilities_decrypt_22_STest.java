package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class EncryptionUtilities_decrypt_22_STest {

    @Test
    public void testDecrypt() {
        // Arrange: a known key (16‑character length for AES) and plaintext
        String key = "MySuperSecretKey";               // 16 characters
        String plainText = "The quick brown fox jumps over the lazy dog";

        // Act: encrypt the plaintext, then decrypt it back
        String encryptedHex = EncryptionUtilities.encrypt(key, plainText);
        String decryptedText = EncryptionUtilities.decrypt(key, encryptedHex);

        // Assert: the decrypted text must match the original plaintext
        assertEquals("Decrypted text should equal the original plaintext",
                     plainText, decryptedText);

        // Additional sanity check: using a wrong key should not produce the original text
        String wrongKey = "WrongSecretKey12";          // also 16 characters
        String wrongDecryption = EncryptionUtilities.decrypt(wrongKey, encryptedHex);
        assertNotEquals("Decryption with an incorrect key must not equal the original plaintext",
                        plainText, wrongDecryption);
    }
}
