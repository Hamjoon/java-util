package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class EncryptionUtilities_encrypt_20_SBDUTest {

    @Test
    public void testEncrypt() {
        // Arrange
        String key = "testKey12345678"; // 16‑character key for AES‑128
        String content = "Hello World!";

        // Act
        String encrypted = EncryptionUtilities.encrypt(key, content);

        // Assert – basic contract
        assertNotNull("Encrypted value should not be null", encrypted);
        assertTrue("Encrypted value should be a hex string", encrypted.matches("[0-9a-fA-F]+"));
        assertEquals("Hex string length should be even", 0, encrypted.length() % 2);

        // Decrypt back to verify correctness
        String decrypted = EncryptionUtilities.decrypt(key, encrypted);
        assertEquals("Decrypted value should match original content", content, decrypted);

        // Deterministic output for same key/content (AES/ECB default)
        String encryptedAgain = EncryptionUtilities.encrypt(key, content);
        assertEquals("Encrypting the same data with the same key should be deterministic", encrypted, encryptedAgain);

        // Verify that a null key results in IllegalStateException
        try {
            EncryptionUtilities.encrypt(null, content);
            fail("Expected IllegalStateException when key is null");
        } catch (IllegalStateException expected) {
            // Expected path
        }
    }
}
