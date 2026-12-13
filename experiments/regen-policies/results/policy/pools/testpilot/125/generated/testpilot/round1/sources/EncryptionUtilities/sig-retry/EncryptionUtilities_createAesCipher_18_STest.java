package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import javax.crypto.Cipher;
import java.nio.charset.StandardCharsets;

public class EncryptionUtilities_createAesCipher_18_STest {

    @Test
    public void testCreateAesCipher() throws Exception {
        // Arrange: a 16‑character key (128‑bit) and a sample plaintext
        String key = "testkey12345678";
        String plaintext = "HelloWorld12345"; // 15 chars, will be padded by AES block handling
        byte[] plainBytes = plaintext.getBytes(StandardCharsets.UTF_8);

        // Act: create encrypt and decrypt ciphers using the utility method
        Cipher encryptCipher = EncryptionUtilities.createAesCipher(key, Cipher.ENCRYPT_MODE);
        Cipher decryptCipher = EncryptionUtilities.createAesCipher(key, Cipher.DECRYPT_MODE);

        // Verify that the cipher algorithm is AES (the exact transformation may include mode/padding)
        assertTrue("Cipher algorithm should start with AES", encryptCipher.getAlgorithm().startsWith("AES"));

        // Encrypt the plaintext
        byte[] encrypted = encryptCipher.doFinal(plainBytes);

        // Decrypt the ciphertext
        byte[] decrypted = decryptCipher.doFinal(encrypted);

        // Assert that the decrypted bytes match the original plaintext bytes
        assertArrayEquals(plainBytes, decrypted);
    }
}
