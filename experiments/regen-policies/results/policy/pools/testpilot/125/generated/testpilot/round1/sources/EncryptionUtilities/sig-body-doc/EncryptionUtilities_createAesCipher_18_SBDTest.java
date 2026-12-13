package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;

import javax.crypto.Cipher;

import static org.junit.Assert.*;

public class EncryptionUtilities_createAesCipher_18_SBDTest {

    @Test
    public void testCreateAesCipher() throws Exception {
        // Arrange
        String key = "mySecretKey12345";               // arbitrary key string
        String original = "Hello, World!";             // sample plaintext

        // Act
        Cipher encryptCipher = EncryptionUtilities.createAesCipher(key, Cipher.ENCRYPT_MODE);
        Cipher decryptCipher = EncryptionUtilities.createAesCipher(key, Cipher.DECRYPT_MODE);

        // Assert basic properties
        assertNotNull("Encrypt cipher should not be null", encryptCipher);
        assertNotNull("Decrypt cipher should not be null", decryptCipher);
        assertEquals("Cipher algorithm must be AES/CBC/PKCS5Padding",
                     "AES/CBC/PKCS5Padding", encryptCipher.getAlgorithm());

        // Encrypt the plaintext
        byte[] encrypted = encryptCipher.doFinal(original.getBytes("UTF-8"));
        assertNotNull("Encrypted data should not be null", encrypted);
        assertTrue("Encrypted data should have non‑zero length", encrypted.length > 0);

        // Decrypt the ciphertext
        byte[] decrypted = decryptCipher.doFinal(encrypted);
        assertNotNull("Decrypted data should not be null", decrypted);

        // Verify that decryption yields the original plaintext
        String roundTrip = new String(decrypted, "UTF-8");
        assertEquals("Decrypted text must match the original", original, roundTrip);
    }
}
