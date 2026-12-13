package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import javax.crypto.Cipher;
import java.util.Arrays;

/**
 * Tests for {@link EncryptionUtilities#createAesDecryptionCipher(String)}.
 */
public class EncryptionUtilities_createAesDecryptionCipher_17_SDUTest {

    @Test
    public void testCreateAesDecryptionCipher() throws Exception {
        // Arrange
        String password = "SuperSecretPassword123!";
        byte[] plainText = "The quick brown fox jumps over the lazy dog".getBytes("UTF-8");

        // Act – create an encryption cipher and encrypt the data
        Cipher encryptCipher = EncryptionUtilities.createAesEncryptionCipher(password);
        byte[] cipherText = encryptCipher.doFinal(plainText);

        // Act – create a decryption cipher and decrypt the data
        Cipher decryptCipher = EncryptionUtilities.createAesDecryptionCipher(password);
        byte[] decrypted = decryptCipher.doFinal(cipherText);

        // Assert – the decrypted bytes must match the original plaintext
        assertArrayEquals("Decrypted data should equal the original plaintext", plainText, decrypted);

        // Additional sanity checks on the returned Cipher instance
        assertNotNull("Decryption cipher must not be null", decryptCipher);
        assertTrue("Cipher algorithm should contain AES", decryptCipher.getAlgorithm().toUpperCase().contains("AES"));
        // The mode of the Cipher is not directly exposed, but we can verify it is initialized for decryption
        // by checking that a call to doFinal with ciphertext succeeds (already done above).
    }
}
