package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;

import javax.crypto.Cipher;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class EncryptionUtilities_createAesDecryptionCipher_17_SBDUTest {

    @Test
    public void testCreateAesDecryptionCipher() throws Exception {
        // Arrange – a deterministic key and sample data
        String key = "testPassword123!";
        byte[] plainText = "The quick brown fox jumps over the lazy dog".getBytes(StandardCharsets.UTF_8);

        // Act – create encryption and decryption ciphers using the utility methods
        Cipher encryptCipher = EncryptionUtilities.createAesEncryptionCipher(key);
        Cipher decryptCipher = EncryptionUtilities.createAesDecryptionCipher(key);

        // Assert – both ciphers report the full AES transformation used by the utility
        String expectedTransformation = "AES/CBC/PKCS5Padding";
        assertEquals(expectedTransformation, encryptCipher.getAlgorithm());
        assertEquals(expectedTransformation, decryptCipher.getAlgorithm());

        // Encrypt the plaintext
        byte[] encrypted = encryptCipher.doFinal(plainText);
        assertNotNull(encrypted);
        assertFalse("Encrypted data should differ from plaintext", java.util.Arrays.equals(plainText, encrypted));

        // Decrypt the ciphertext
        byte[] decrypted = decryptCipher.doFinal(encrypted);
        assertNotNull(decrypted);

        // The decrypted bytes must match the original plaintext
        assertArrayEquals("Decrypted data must equal the original plaintext", plainText, decrypted);
    }
}
