package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class EncryptionUtilities_encrypt_20_STest {

    @Test
    public void testEncrypt() {
        // Arrange
        String key = "mySecretKey";
        String content = "Hello World!";

        // Act – encrypt the same content twice with the same key
        String encrypted1 = EncryptionUtilities.encrypt(key, content);
        String encrypted2 = EncryptionUtilities.encrypt(key, content);

        // Assert – result is deterministic and non‑null
        assertNotNull("Encryption result should not be null", encrypted1);
        assertEquals("Encrypting the same content with the same key must be deterministic",
                     encrypted1, encrypted2);

        // Act – encrypt with a different key
        String encryptedWithOtherKey = EncryptionUtilities.encrypt("otherKey", content);

        // Assert – different key must produce a different ciphertext
        assertThat("Different keys should yield different ciphertexts",
                   encryptedWithOtherKey, Matchers.not(Matchers.equalTo(encrypted1)));

        // Act – encrypt an empty string
        String emptyEncrypted = EncryptionUtilities.encrypt(key, "");

        // Assert – empty content still yields a non‑null result (could be empty or a constant)
        assertNotNull("Encryption of empty string should not be null", emptyEncrypted);

        // Verify that passing a null content throws an exception (implementation‑defined)
        try {
            EncryptionUtilities.encrypt(key, null);
            fail("Expected an exception when encrypting null content");
        } catch (Exception ignored) {
            // Expected path – any exception type is acceptable for this contract test
        }

        // Verify that passing a null key throws an exception (implementation‑defined)
        try {
            EncryptionUtilities.encrypt(null, content);
            fail("Expected an exception when encrypting with a null key");
        } catch (Exception ignored) {
            // Expected path
        }
    }
}
