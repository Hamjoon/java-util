package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import javax.crypto.Cipher;
import java.nio.charset.StandardCharsets;

public class EncryptionUtilities_createAesCipher_18_SBTest {

    @Test
    public void testCreateAesCipher() throws Exception {
        // Arrange
        String key = "mySecretKey12345"; // arbitrary key string
        String plaintext = "The quick brown fox jumps over the lazy dog";

        // Act – create encrypting cipher and encrypt the plaintext
        Cipher encryptCipher = EncryptionUtilities.createAesCipher(key, Cipher.ENCRYPT_MODE);
        // The algorithm string may include mode/padding (e.g., "AES/CBC/PKCS5Padding").
        // Verify that the base algorithm is AES.
        assertTrue("Cipher algorithm should start with AES", encryptCipher.getAlgorithm().startsWith("AES"));
        byte[] encrypted = encryptCipher.doFinal(plaintext.getBytes(StandardCharsets.UTF_8));

        // Act – create decrypting cipher with the same key and decrypt the ciphertext
        Cipher decryptCipher = EncryptionUtilities.createAesCipher(key, Cipher.DECRYPT_MODE);
        assertTrue("Cipher algorithm should start with AES", decryptCipher.getAlgorithm().startsWith("AES"));
        byte[] decrypted = decryptCipher.doFinal(encrypted);
        String result = new String(decrypted, StandardCharsets.UTF_8);

        // Assert – the decrypted text must match the original plaintext
        assertEquals(plaintext, result);
    }
}
