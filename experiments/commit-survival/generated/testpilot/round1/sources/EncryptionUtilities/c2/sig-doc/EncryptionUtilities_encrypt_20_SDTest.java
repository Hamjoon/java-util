package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class EncryptionUtilities_encrypt_20_SDTest {

    @Test
    public void testEncrypt() {
        // Arrange
        String key1 = "mySecretKey12345";
        String key2 = "anotherSecretKey";
        String content = "Hello World!";

        // Act
        String encrypted1 = EncryptionUtilities.encrypt(key1, content);
        String encrypted2 = EncryptionUtilities.encrypt(key1, content); // same inputs
        String encryptedDiffKey = EncryptionUtilities.encrypt(key2, content); // different key

        // Assert – basic sanity checks
        assertNotNull("Encryption result should not be null", encrypted1);
        assertFalse("Encryption result should not be empty", encrypted1.isEmpty());

        // Assert – result is a hex string (only 0‑9, a‑f, A‑F)
        assertThat("Encrypted string should be hex", encrypted1, matchesPattern("^[0-9A-Fa-f]+$"));

        // Assert – deterministic for same key/content
        assertEquals("Encrypting the same content with the same key must produce identical output",
                     encrypted1, encrypted2);

        // Assert – different key produces different ciphertext
        assertNotEquals("Different keys should produce different ciphertexts",
                        encrypted1, encryptedDiffKey);
    }
}
