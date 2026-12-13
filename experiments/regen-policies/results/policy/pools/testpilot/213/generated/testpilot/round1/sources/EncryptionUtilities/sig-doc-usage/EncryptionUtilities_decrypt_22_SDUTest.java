package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class EncryptionUtilities_decrypt_22_SDUTest {

    @Test
    public void testDecrypt() {
        // Arrange
        String key = "mySecretKey";
        String original = "Sensitive data that needs encryption!";

        // Act
        String encrypted = EncryptionUtilities.encrypt(key, original);
        String decrypted = EncryptionUtilities.decrypt(key, encrypted);

        // Assert
        assertNotNull("Encrypted string should not be null", encrypted);
        assertNotNull("Decrypted string should not be null", decrypted);
        assertEquals("Decrypted text should match the original", original, decrypted);
    }
}
