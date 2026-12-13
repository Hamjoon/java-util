package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class EncryptionUtilities_decrypt_22_SDTest {

    @Test
    public void testDecrypt() {
        // Arrange: define a key and a plain text value
        String key = "mySecretKey123";
        String original = "The quick brown fox jumps over the lazy dog 0123456789!@#";

        // Act: encrypt the original text, then decrypt it back
        String encryptedHex = EncryptionUtilities.encrypt(key, original);
        String decrypted = EncryptionUtilities.decrypt(key, encryptedHex);

        // Assert: the decrypted text must match the original
        assertEquals("Decrypted text should be identical to the original", original, decrypted);
    }
}
