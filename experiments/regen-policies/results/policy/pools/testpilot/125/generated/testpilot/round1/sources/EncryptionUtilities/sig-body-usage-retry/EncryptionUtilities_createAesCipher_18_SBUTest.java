package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import javax.crypto.Cipher;
import java.nio.charset.StandardCharsets;

public class EncryptionUtilities_createAesCipher_18_SBUTest {

    @Test
    public void testCreateAesCipher() throws Exception {
        // Arrange
        String password = "mySecretPassword";

        // Act – create an encrypt‑mode cipher and a decrypt‑mode cipher
        Cipher encryptCipher = EncryptionUtilities.createAesCipher(password, Cipher.ENCRYPT_MODE);
        Cipher decryptCipher = EncryptionUtilities.createAesCipher(password, Cipher.DECRYPT_MODE);

        // Assert – both ciphers are non‑null and use the AES algorithm (allowing any mode/padding suffix)
        assertNotNull("Encrypt cipher should not be null", encryptCipher);
        assertNotNull("Decrypt cipher should not be null", decryptCipher);
        assertThat("Cipher algorithm must start with AES", encryptCipher.getAlgorithm(),
                Matchers.startsWith("AES"));
        assertThat("Cipher algorithm must start with AES", decryptCipher.getAlgorithm(),
                Matchers.startsWith("AES"));

        // Encrypt a sample plaintext
        String plainText = "Hello World!";
        byte[] plainBytes = plainText.getBytes(StandardCharsets.UTF_8);
        byte[] encrypted = encryptCipher.doFinal(plainBytes);

        // Verify encryption produced output
        assertNotNull("Encrypted bytes should not be null", encrypted);
        assertThat("Encrypted data should have positive length", encrypted.length,
                Matchers.greaterThan(0));

        // Decrypt and verify we get the original plaintext back
        byte[] decrypted = decryptCipher.doFinal(encrypted);
        String decryptedText = new String(decrypted, StandardCharsets.UTF_8);
        assertEquals("Decrypted text must match original", plainText, decryptedText);
    }
}
