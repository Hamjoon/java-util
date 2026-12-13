package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import javax.crypto.Cipher;

public class EncryptionUtilities_createAesCipher_18_SBUTest {

    @Test
    public void testCreateAesCipher() throws Exception {
        // Arrange
        String password = "mySecretPassword123!";
        byte[] plainText = "The quick brown fox jumps over the lazy dog".getBytes("UTF-8");

        // Act: create encrypt and decrypt ciphers using the same password
        Cipher encryptCipher = EncryptionUtilities.createAesCipher(password, Cipher.ENCRYPT_MODE);
        Cipher decryptCipher = EncryptionUtilities.createAesCipher(password, Cipher.DECRYPT_MODE);

        // Verify that the ciphers are configured for AES (allowing any mode/padding)
        assertTrue("Encrypt cipher should be an AES cipher", encryptCipher.getAlgorithm().startsWith("AES"));
        assertTrue("Decrypt cipher should be an AES cipher", decryptCipher.getAlgorithm().startsWith("AES"));

        // Encrypt the plaintext
        byte[] cipherText = encryptCipher.doFinal(plainText);

        // Decrypt the ciphertext
        byte[] decrypted = decryptCipher.doFinal(cipherText);

        // Assert: decrypted data matches the original plaintext
        assertArrayEquals("Decrypted bytes should match the original plaintext", plainText, decrypted);
    }
}
