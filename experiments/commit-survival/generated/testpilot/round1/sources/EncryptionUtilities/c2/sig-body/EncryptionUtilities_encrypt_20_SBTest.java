package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class EncryptionUtilities_encrypt_20_SBTest {

    @Test
    public void testEncrypt() {
        // Normal usage – same key/content should always produce the same encrypted string
        String key = "mySecretKey12345";          // 16‑character key (AES‑128 compatible)
        String content = "Hello World!";

        String encrypted = EncryptionUtilities.encrypt(key, content);
        assertNotNull("Encrypted value should not be null", encrypted);
        assertNotEquals("Encrypted value should differ from the original content", content, encrypted);

        String encryptedAgain = EncryptionUtilities.encrypt(key, content);
        assertEquals("Encrypting the same data with the same key must be deterministic",
                     encrypted, encryptedAgain);

        // Edge case – null key should result in an IllegalStateException
        try {
            EncryptionUtilities.encrypt(null, content);
            fail("Expected IllegalStateException when key is null");
        } catch (IllegalStateException e) {
            assertThat(e.getMessage(), Matchers.containsString("Error occurred encrypting data"));
        }

        // Edge case – null content should also result in an IllegalStateException
        try {
            EncryptionUtilities.encrypt(key, null);
            fail("Expected IllegalStateException when content is null");
        } catch (IllegalStateException e) {
            assertThat(e.getMessage(), Matchers.containsString("Error occurred encrypting data"));
        }
    }
}
