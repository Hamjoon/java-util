package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class EncryptionUtilities_decrypt_22_STest {

    @Test
    public void testDecrypt() {
        // Arrange: define a key and a known plaintext.
        String key = "testKey123";
        String plainText = "The quick brown fox jumps over the lazy dog.";

        // Act: encrypt the plaintext using the same utility (so we have a valid hex string),
        // then decrypt it back.
        String encryptedHex = EncryptionUtilities.encrypt(key, plainText);
        String decryptedText = EncryptionUtilities.decrypt(key, encryptedHex);

        // Assert: the decrypted text must be identical to the original plaintext.
        assertEquals("Decrypted text should match the original plain text", plainText, decryptedText);
    }
}
