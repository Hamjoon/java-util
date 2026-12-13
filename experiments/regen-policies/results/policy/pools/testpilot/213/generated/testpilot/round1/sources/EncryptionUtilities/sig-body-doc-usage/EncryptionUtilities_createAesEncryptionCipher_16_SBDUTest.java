package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;

import javax.crypto.Cipher;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class EncryptionUtilities_createAesEncryptionCipher_16_SBDUTest {

    @Test
    public void testCreateAesEncryptionCipher() throws Exception {
        // Arrange
        String key = "testPassword";
        byte[] plainText = "Hello World".getBytes(StandardCharsets.UTF_8);

        // Act
        Cipher encryptCipher = EncryptionUtilities.createAesEncryptionCipher(key);
        Cipher decryptCipher = EncryptionUtilities.createAesDecryptionCipher(key);

        // Verify that the cipher algorithm is as documented
        assertEquals("AES/CBC/PKCS5Padding", encryptCipher.getAlgorithm());

        // Encrypt the data
        byte[] cipherText = encryptCipher.doFinal(plainText);
        assertNotNull(cipherText);
        assertTrue(cipherText.length > 0);

        // Decrypt the data
        byte[] decrypted = decryptCipher.doFinal(cipherText);
        assertNotNull(decrypted);

        // Assert that decryption yields the original plaintext
        assertArrayEquals(plainText, decrypted);
    }
}
