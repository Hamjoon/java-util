package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import javax.crypto.Cipher;
import java.nio.charset.StandardCharsets;

public class EncryptionUtilities_createAesCipher_18_SBTest {

    @Test
    public void testCreateAesCipher() throws Exception {
        // Arrange: a deterministic key and a simple plaintext
        String key = "mySecretKey12345";
        String plaintext = "Hello, AES!";

        // Act: create an encrypt‑mode Cipher and encrypt the plaintext
        Cipher encryptCipher = EncryptionUtilities.createAesCipher(key, Cipher.ENCRYPT_MODE);
        assertNotNull("Encrypt Cipher should not be null", encryptCipher);
        assertEquals("Cipher algorithm should be AES", "AES", encryptCipher.getAlgorithm());

        byte[] encrypted = encryptCipher.doFinal(plaintext.getBytes(StandardCharsets.UTF_8));

        // Act: create a decrypt‑mode Cipher with the same key and decrypt the ciphertext
        Cipher decryptCipher = EncryptionUtilities.createAesCipher(key, Cipher.DECRYPT_MODE);
        assertNotNull("Decrypt Cipher should not be null", decryptCipher);
        assertEquals("Cipher algorithm should be AES", "AES", decryptCipher.getAlgorithm());

        byte[] decrypted = decryptCipher.doFinal(encrypted);
        String result = new String(decrypted, StandardCharsets.UTF_8);

        // Assert: the decrypted text matches the original plaintext
        assertEquals("Decrypted text should equal original plaintext", plaintext, result);
    }
}
