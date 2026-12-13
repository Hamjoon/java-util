package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class EncryptionUtilities_encrypt_20_SBTest {

    @Test
    public void testEncrypt() {
        // Arrange
        String key = "1234567890123456";          // 16‑byte key (AES‑128)
        String content = "TestContent";

        // Act – encrypt the same content twice
        String encrypted1 = EncryptionUtilities.encrypt(key, content);
        String encrypted2 = EncryptionUtilities.encrypt(key, content);

        // Assert – encryption is deterministic for the same inputs
        assertNotNull("Encryption result should not be null", encrypted1);
        assertEquals("Encrypting the same content with the same key must yield identical results",
                     encrypted1, encrypted2);

        // Act – encrypt a different content with the same key
        String encryptedDiff = EncryptionUtilities.encrypt(key, content + "X");

        // Assert – different plaintext must produce a different ciphertext
        assertNotEquals("Different content should produce a different encrypted string",
                        encrypted1, encryptedDiff);

        // Verify that a null key results in an IllegalStateException wrapped around the original cause
        try {
            EncryptionUtilities.encrypt(null, content);
            fail("Expected IllegalStateException when key is null");
        } catch (IllegalStateException e) {
            assertThat("Exception message should indicate encryption error",
                       e.getMessage(), Matchers.containsString("Error occurred encrypting data"));
        }
    }
}
