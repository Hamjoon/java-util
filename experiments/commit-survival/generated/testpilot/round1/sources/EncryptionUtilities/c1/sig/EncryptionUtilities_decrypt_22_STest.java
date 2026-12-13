package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class EncryptionUtilities_decrypt_22_STest {

    @Test
    public void testDecrypt() {
        // Arrange: define a key and a clear‑text value.
        String key = "testKey123";
        String clearText = "The quick brown fox jumps over the lazy dog.";

        // Act: encrypt the clear‑text using the same utility, then decrypt it.
        String encryptedHex = EncryptionUtilities.encrypt(key, clearText);
        assertNotNull("Encryption should produce a non‑null hex string", encryptedHex);

        String decryptedText = EncryptionUtilities.decrypt(key, encryptedHex);

        // Assert: the decrypted text must match the original clear‑text.
        assertEquals("Decrypted text should equal the original clear text", clearText, decryptedText);
    }
}
