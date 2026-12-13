package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link EncryptionUtilities#encrypt(String, String)}.
 * The test verifies that:
 * <ul>
 *   <li>Encrypting the same content with the same key yields the same ciphertext.</li>
 *   <li>Encrypting the same content with a different key yields a different ciphertext.</li>
 *   <li>The method never returns {@code null} for non‑null inputs.</li>
 * </ul>
 */
public class EncryptionUtilities_encrypt_20_STest {

    @Test
    public void testEncrypt() {
        // Arrange
        String key1 = "mySecretKey12345";
        String key2 = "anotherSecretKey67890";
        String content = "Hello World! This is a test.";

        // Act
        String encrypted1a = EncryptionUtilities.encrypt(key1, content);
        String encrypted1b = EncryptionUtilities.encrypt(key1, content);
        String encrypted2 = EncryptionUtilities.encrypt(key2, content);

        // Assert: encryption is deterministic for the same key/content
        assertNotNull("Encryption result should not be null", encrypted1a);
        assertNotNull("Encryption result should not be null", encrypted1b);
        assertEquals("Encrypting with the same key/content should produce identical results",
                     encrypted1a, encrypted1b);

        // Assert: different keys produce different ciphertexts
        assertNotNull("Encryption result with a different key should not be null", encrypted2);
        assertThat("Ciphertexts for different keys should differ", encrypted2,
                   Matchers.not(Matchers.equalTo(encrypted1a)));

        // Additional sanity check: encrypting an empty string should still return a non‑null value
        String emptyEncrypted = EncryptionUtilities.encrypt(key1, "");
        assertNotNull("Encrypting an empty string should not return null", emptyEncrypted);
    }
}
