package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;

import javax.crypto.Cipher;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class EncryptionUtilities_createAesDecryptionCipher_17_SBUTest {

    @Test
    public void testCreateAesDecryptionCipher() throws Exception {
        // Arrange – a password and a sample plaintext
        String password = "MySecretPassword!@#123";
        byte[] plainText = "The quick brown fox jumps over the lazy dog".getBytes(StandardCharsets.UTF_8);

        // Act – create the encryption and decryption ciphers using the same password
        Cipher encryptCipher = EncryptionUtilities.createAesEncryptionCipher(password);
        Cipher decryptCipher = EncryptionUtilities.createAesDecryptionCipher(password);

        // Verify that the returned cipher is for AES (the exact transformation may include mode/padding)
        assertNotNull("Decryption cipher should not be null", decryptCipher);
        assertTrue("Cipher algorithm should contain AES", decryptCipher.getAlgorithm().contains("AES"));

        // Encrypt the plaintext
        byte[] cipherText = encryptCipher.doFinal(plainText);
        assertNotNull("Cipher text should not be null", cipherText);
        assertFalse("Cipher text should differ from plain text", java.util.Arrays.equals(plainText, cipherText));

        // Decrypt the ciphertext
        byte[] decrypted = decryptCipher.doFinal(cipherText);
        assertNotNull("Decrypted bytes should not be null", decrypted);

        // Assert that decryption restores the original plaintext
        assertArrayEquals("Decrypted data must match the original plaintext", plainText, decrypted);
    }
}
