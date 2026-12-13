package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import javax.crypto.Cipher;
import java.util.Arrays;

public class EncryptionUtilities_createAesCipher_18_SBTest {

    @Test
    public void testCreateAesCipher() throws Exception {
        // Arrange: a deterministic key and sample plaintext
        String key = "myTestSecretKey123"; // arbitrary string; EncryptionUtilities will derive a 128‑bit key
        byte[] plainText = "JUnitTestPayload".getBytes("UTF-8");

        // Act: create encrypt and decrypt ciphers using the utility method
        Cipher encryptCipher = EncryptionUtilities.createAesCipher(key, Cipher.ENCRYPT_MODE);
        Cipher decryptCipher = EncryptionUtilities.createAesCipher(key, Cipher.DECRYPT_MODE);

        // Assert basic properties of the returned Cipher instances
        assertNotNull("Encrypt cipher should not be null", encryptCipher);
        assertNotNull("Decrypt cipher should not be null", decryptCipher);

        // EncryptionUtilities creates a Cipher with the transformation "AES/CBC/PKCS5Padding"
        // so we check for that exact algorithm string.
        assertEquals("Cipher algorithm must be AES/CBC/PKCS5Padding",
                     "AES/CBC/PKCS5Padding", encryptCipher.getAlgorithm());
        assertEquals("Cipher algorithm must be AES/CBC/PKCS5Padding",
                     "AES/CBC/PKCS5Padding", decryptCipher.getAlgorithm());

        // Perform encryption
        byte[] cipherText = encryptCipher.doFinal(plainText);
        assertNotNull("Cipher text should not be null", cipherText);
        assertFalse("Cipher text should differ from plain text", Arrays.equals(plainText, cipherText));

        // Perform decryption
        byte[] decrypted = decryptCipher.doFinal(cipherText);
        assertNotNull("Decrypted text should not be null", decrypted);
        assertArrayEquals("Decrypted bytes must match original plain text", plainText, decrypted);
    }
}
