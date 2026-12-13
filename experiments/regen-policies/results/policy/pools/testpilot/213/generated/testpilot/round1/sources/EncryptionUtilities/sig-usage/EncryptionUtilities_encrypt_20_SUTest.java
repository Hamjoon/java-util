package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class EncryptionUtilities_encrypt_20_SUTest {

    @Test
    public void testEncrypt() {
        // Arrange
        String key = "testKey123";
        String content = "Sensitive data with symbols !@#$%^&*()";

        // Act
        String encrypted = EncryptionUtilities.encrypt(key, content);

        // Assert
        assertNotNull("Encrypted string should not be null", encrypted);
        assertThat("Encrypted string should not be empty", encrypted.length(), Matchers.greaterThan(0));
        assertNotEquals("Encrypted string should differ from original content", content, encrypted);

        // Verify that decryption restores the original content
        String decrypted = EncryptionUtilities.decrypt(key, encrypted);
        assertEquals("Decrypted content should match the original", content, decrypted);
    }
}
