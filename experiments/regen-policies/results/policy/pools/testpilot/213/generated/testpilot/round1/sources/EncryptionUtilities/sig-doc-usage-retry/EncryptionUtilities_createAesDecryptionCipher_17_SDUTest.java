package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;

import javax.crypto.Cipher;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class EncryptionUtilities_createAesDecryptionCipher_17_SDUTest {

    @Test
    public void testCreateAesDecryptionCipher() throws Exception {
        // Arrange
        String password = "testPassword123!";
        byte[] plainText = "Hello, World!".getBytes(StandardCharsets.UTF_8);

        // Act – create encryption cipher and encrypt the data
        Cipher encryptCipher = EncryptionUtilities.createAesEncryptionCipher(password);
        assertNotNull("Encryption cipher should not be null", encryptCipher);
        // The actual transformation used by the utility is AES/CBC/PKCS5Padding
        assertEquals("Encryption cipher algorithm should be AES/CBC/PKCS5Padding",
                "AES/CBC/PKCS5Padding", encryptCipher.getAlgorithm());

        byte[] cipherText = encryptCipher.doFinal(plainText);

        // Act – create decryption cipher using the method under test
        Cipher decryptCipher = EncryptionUtilities.createAesDecryptionCipher(password);
        assertNotNull("Decryption cipher should not be null", decryptCipher);
        assertEquals("Decryption cipher algorithm should be AES/CBC/PKCS5Padding",
                "AES/CBC/PKCS5Padding", decryptCipher.getAlgorithm());

        // Decrypt the data
        byte[] decryptedText = decryptCipher.doFinal(cipherText);

        // Assert – the decrypted data must match the original plaintext
        assertArrayEquals("Decrypted text should match the original plaintext", plainText, decryptedText);
    }
}
