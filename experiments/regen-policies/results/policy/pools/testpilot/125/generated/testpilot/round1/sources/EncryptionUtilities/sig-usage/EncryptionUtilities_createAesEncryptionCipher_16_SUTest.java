package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import javax.crypto.Cipher;
import java.nio.charset.StandardCharsets;

public class EncryptionUtilities_createAesEncryptionCipher_16_SUTest {

    @Test
    public void testCreateAesEncryptionCipher() throws Exception {
        // Arrange
        String password = "testPassword123!";
        byte[] plainText = "The quick brown fox jumps over the lazy dog".getBytes(StandardCharsets.UTF_8);

        // Act – create encryption cipher and encrypt the data
        Cipher encryptCipher = EncryptionUtilities.createAesEncryptionCipher(password);
        assertNotNull("Encryption cipher should not be null", encryptCipher);
        assertEquals("Cipher algorithm should be AES/CBC/PKCS5Padding",
                     "AES/CBC/PKCS5Padding", encryptCipher.getAlgorithm());

        byte[] cipherText = encryptCipher.doFinal(plainText);
        assertNotNull("Cipher text should not be null", cipherText);
        assertFalse("Cipher text should differ from plain text", java.util.Arrays.equals(plainText, cipherText));

        // Act – create decryption cipher and decrypt the data
        Cipher decryptCipher = EncryptionUtilities.createAesDecryptionCipher(password);
        assertNotNull("Decryption cipher should not be null", decryptCipher);
        assertEquals("Cipher algorithm should be AES/CBC/PKCS5Padding",
                     "AES/CBC/PKCS5Padding", decryptCipher.getAlgorithm());

        byte[] recoveredPlainText = decryptCipher.doFinal(cipherText);

        // Assert – recovered plain text matches original
        assertArrayEquals("Decrypted data must match the original plain text", plainText, recoveredPlainText);
    }
}
