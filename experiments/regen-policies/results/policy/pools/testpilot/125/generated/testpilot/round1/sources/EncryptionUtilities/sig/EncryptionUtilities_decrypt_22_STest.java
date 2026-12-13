package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class EncryptionUtilities_decrypt_22_STest {

    @Test
    public void testDecrypt() {
        // Arrange: define a key and a clear‑text value.
        String key = "MySuperSecretKey123!";
        String clearText = "The quick brown fox jumps over the lazy dog";

        // Act: encrypt the clear text, then decrypt the resulting hex string.
        String encryptedHex = EncryptionUtilities.encrypt(key, clearText);
        String decryptedText = EncryptionUtilities.decrypt(key, encryptedHex);

        // Assert: the decrypted text must be identical to the original clear text.
        assertEquals("Decrypted text should match the original clear text", clearText, decryptedText);
    }
}
