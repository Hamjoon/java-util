package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class EncryptionUtilities_decrypt_22_SDTest {

    @Test
    public void testDecrypt() {
        // Arrange – a known key and plaintext
        String key = "testKey123";
        String plainText = "The quick brown fox jumps over the lazy dog.";

        // Act – encrypt the plaintext (using the companion encrypt method) and then decrypt it
        String encryptedHex = EncryptionUtilities.encrypt(key, plainText);
        assertNotNull("Encryption should produce a non‑null hex string", encryptedHex);

        String decrypted = EncryptionUtilities.decrypt(key, encryptedHex);
        assertEquals("Decrypted text must match the original plaintext", plainText, decrypted);

        // Assert – using a wrong key must result in an IllegalStateException
        try {
            EncryptionUtilities.decrypt("wrongKey", encryptedHex);
            fail("Decrypting with an incorrect key should throw IllegalStateException");
        } catch (IllegalStateException expected) {
            // expected path
        }

        // Assert – malformed hex input must also result in an IllegalStateException
        try {
            EncryptionUtilities.decrypt(key, "ZZZZ");
            fail("Decrypting malformed hex should throw IllegalStateException");
        } catch (IllegalStateException expected) {
            // expected path
        }
    }
}
