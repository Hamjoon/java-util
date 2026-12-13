package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;

import javax.crypto.Cipher;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class EncryptionUtilities_createAesCipher_18_SBDUTest {

    @Test
    public void testCreateAesCipher() throws Exception {
        // Arrange
        String password = "mySecretPassword";
        String original = "The quick brown fox jumps over the lazy dog";
        byte[] plainBytes = original.getBytes(StandardCharsets.UTF_8);

        // Act – create an encrypt‑mode cipher and a decrypt‑mode cipher using the same key
        Cipher encryptCipher = EncryptionUtilities.createAesCipher(password, Cipher.ENCRYPT_MODE);
        Cipher decryptCipher = EncryptionUtilities.createAesCipher(password, Cipher.DECRYPT_MODE);

        // Assert – both ciphers use the expected algorithm
        assertEquals("AES/CBC/PKCS5Padding", encryptCipher.getAlgorithm());
        assertEquals("AES/CBC/PKCS5Padding", decryptCipher.getAlgorithm());

        // Assert – the IV derived from the key is identical for both ciphers
        assertArrayEquals(encryptCipher.getIV(), decryptCipher.getIV());

        // Act – encrypt then decrypt the data
        byte[] encrypted = encryptCipher.doFinal(plainBytes);
        byte[] decrypted = decryptCipher.doFinal(encrypted);

        // Assert – the round‑trip restores the original plaintext
        assertArrayEquals(plainBytes, decrypted);
    }
}
