package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link EncryptionUtilities#encrypt(String, String)}.
 */
public class EncryptionUtilities_encrypt_20_SDUTest {

    @Test
    public void testEncrypt() {
        // Arrange
        String key = "testKey123";
        String content = "Hello World!";

        // Act
        String encrypted = EncryptionUtilities.encrypt(key, content);

        // Assert – basic contract
        assertNotNull("Encrypted string should not be null", encrypted);
        assertFalse("Encrypted string should not be empty", encrypted.isEmpty());

        // Assert – format (hexadecimal characters only)
        assertThat("Encrypted string should be hexadecimal", encrypted,
                Matchers.matchesPattern("^[0-9a-fA-F]+$"));

        // Assert – round‑trip decryption yields original content
        String decrypted = EncryptionUtilities.decrypt(key, encrypted);
        assertEquals("Decrypted content should match original", content, decrypted);
    }
}
