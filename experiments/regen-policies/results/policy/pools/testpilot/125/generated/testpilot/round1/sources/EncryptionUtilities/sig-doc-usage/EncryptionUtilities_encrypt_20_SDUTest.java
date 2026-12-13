package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.matchesPattern;

/**
 * Tests for {@link EncryptionUtilities#encrypt(String, String)}.
 */
public class EncryptionUtilities_encrypt_20_SDUTest {

    @Test
    public void testEncrypt() {
        // Arrange
        String key = "testKey123";
        String content = "Sensitive data 123!";

        // Act
        String encrypted = EncryptionUtilities.encrypt(key, content);

        // Assert – basic contract
        assertNotNull("Encrypted string should not be null", encrypted);
        assertFalse("Encrypted string should not be empty", encrypted.isEmpty());

        // Assert – format (hexadecimal)
        assertThat("Encrypted string should be hexadecimal", encrypted, matchesPattern("^[0-9a-fA-F]+$"));

        // Assert – round‑trip decryption yields original content
        String decrypted = EncryptionUtilities.decrypt(key, encrypted);
        assertEquals("Decrypted content must equal the original", content, decrypted);

        // Assert – deterministic output for same key/content (AES/ECB style implementation)
        String encryptedAgain = EncryptionUtilities.encrypt(key, content);
        assertEquals("Encryption should be deterministic for identical inputs", encrypted, encryptedAgain);
    }
}
