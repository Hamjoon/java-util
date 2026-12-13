package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import javax.crypto.Cipher;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link EncryptionUtilities#createAesCipher(String, int)}.
 */
public class EncryptionUtilities_createAesCipher_18_SBTest {

    @Test
    public void testCreateAesCipher() throws Exception {
        // Arrange
        String key = "mySecretKey12345";               // arbitrary non‑null key
        byte[] plaintext = "Hello World!".getBytes(StandardCharsets.UTF_8);

        // Act – create an encrypting cipher
        Cipher encryptCipher = EncryptionUtilities.createAesCipher(key, Cipher.ENCRYPT_MODE);

        // Assert – basic properties of the encrypting cipher
        assertNotNull("Cipher should not be null", encryptCipher);
        // EncryptionUtilities creates a cipher with transformation "AES/CBC/PKCS5Padding"
        // so we only assert that the algorithm name starts with "AES"
        assertTrue("Cipher algorithm must start with AES", encryptCipher.getAlgorithm().startsWith("AES"));

        // Perform encryption
        byte[] encrypted = encryptCipher.doFinal(plaintext);
        assertNotNull("Encrypted data should not be null", encrypted);
        assertThat("Encrypted data should have positive length", encrypted.length, Matchers.greaterThan(0));

        // Act – create a decrypting cipher with the same key
        Cipher decryptCipher = EncryptionUtilities.createAesCipher(key, Cipher.DECRYPT_MODE);

        // Assert – basic properties of the decrypting cipher
        assertNotNull("Decrypt cipher should not be null", decryptCipher);
        assertTrue("Decrypt cipher algorithm must start with AES", decryptCipher.getAlgorithm().startsWith("AES"));

        // Perform decryption and verify round‑trip integrity
        byte[] decrypted = decryptCipher.doFinal(encrypted);
        assertArrayEquals("Decrypted data must match original plaintext", plaintext, decrypted);
    }
}
