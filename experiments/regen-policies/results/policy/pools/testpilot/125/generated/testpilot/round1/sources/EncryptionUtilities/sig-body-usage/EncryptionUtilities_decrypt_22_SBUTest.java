package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class EncryptionUtilities_decrypt_22_SBUTest {

    @Test
    public void testDecrypt() {
        // Arrange
        String key = "password";
        String original = "sensitive data";

        // Act: encrypt then decrypt with the same key
        String encrypted = EncryptionUtilities.encrypt(key, original);
        String decrypted = EncryptionUtilities.decrypt(key, encrypted);

        // Assert: the decrypted value matches the original
        assertEquals("Decrypted text should match the original", original, decrypted);

        // Act & Assert: decrypting with a wrong key should result in an IllegalStateException
        try {
            EncryptionUtilities.decrypt("wrongKey", encrypted);
            fail("Expected IllegalStateException when decrypting with an incorrect key");
        } catch (IllegalStateException e) {
            // Expected exception – optionally verify the cause message
            assertNotNull("Exception should have a cause", e.getCause());
        }
    }
}
