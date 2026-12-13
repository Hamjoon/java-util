package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;

import javax.crypto.Cipher;
import java.util.Base64;

import static org.junit.Assert.*;

public class EncryptionUtilities_createAesEncryptionCipher_16_SBDUTest {

    @Test
    public void testCreateAesEncryptionCipher() throws Exception {
        // Arrange
        String key = "testPassword123";

        // Act
        Cipher encryptCipher = EncryptionUtilities.createAesEncryptionCipher(key);
        Cipher decryptCipher = EncryptionUtilities.createAesDecryptionCipher(key);

        // Assert – basic non‑null checks
        assertNotNull("Encryption cipher should not be null", encryptCipher);
        assertNotNull("Decryption cipher should not be null", decryptCipher);

        // Assert – algorithm configuration
        assertEquals("Cipher algorithm must be AES/CBC/PKCS5Padding",
                "AES/CBC/PKCS5Padding", encryptCipher.getAlgorithm());
        assertEquals("Cipher algorithm must be AES/CBC/PKCS5Padding",
                "AES/CBC/PKCS5Padding", decryptCipher.getAlgorithm());

        // Assert – encryption mode (ENCRYPT_MODE) and decryption mode (DECRYPT_MODE)
        // Cipher does not expose the mode directly, but we can verify behaviour:
        byte[] plain = "The quick brown fox jumps over the lazy dog".getBytes("UTF-8");
        byte[] encrypted = encryptCipher.doFinal(plain);
        assertNotNull("Encrypted data should not be null", encrypted);
        assertFalse("Encrypted data should differ from plaintext", java.util.Arrays.equals(plain, encrypted));

        // Decrypt and verify round‑trip
        byte[] decrypted = decryptCipher.doFinal(encrypted);
        assertArrayEquals("Decrypted data must match original plaintext", plain, decrypted);

        // Additional sanity: the encrypted output should be reproducible with the same key and IV
        // (IV is derived deterministically from the key in EncryptionUtilities)
        Cipher encryptCipher2 = EncryptionUtilities.createAesEncryptionCipher(key);
        byte[] encrypted2 = encryptCipher2.doFinal(plain);
        assertArrayEquals("Encryption with same key must produce identical ciphertext", encrypted, encrypted2);
    }
}
