package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class EncryptionUtilities_createAesCipher_18_SBTest {

    @Test
    public void testCreateAesCipher() throws Exception {
        // Arrange: a deterministic key and a simple plaintext
        String key = "mySecretKey12345";
        String plaintext = "Hello, AES!";

        // Act: create an encrypt‑mode Cipher and encrypt the plaintext
        Cipher encryptCipher = EncryptionUtilities.createAesCipher(key, Cipher.ENCRYPT_MODE);
        assertNotNull("Encrypt Cipher should not be null", encryptCipher);
        // The concrete implementation uses AES/CBC/PKCS5Padding – we only require it to start with "AES"
        assertTrue("Cipher algorithm should start with AES", encryptCipher.getAlgorithm().startsWith("AES"));

        byte[] encrypted = encryptCipher.doFinal(plaintext.getBytes(StandardCharsets.UTF_8));

        // Retrieve the IV that was randomly generated during encryption
        byte[] iv = encryptCipher.getIV();
        assertNotNull("IV should not be null after encryption", iv);

        // Build the secret key exactly as EncryptionUtilities does
        SecretKeySpec secretKey = new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "AES");

        // Act: create a decrypt‑mode Cipher and initialise it with the same IV
        Cipher decryptCipher = EncryptionUtilities.createAesCipher(key, Cipher.DECRYPT_MODE);
        assertNotNull("Decrypt Cipher should not be null", decryptCipher);
        assertTrue("Cipher algorithm should start with AES", decryptCipher.getAlgorithm().startsWith("AES"));

        // Re‑initialise the decrypt cipher with the captured IV so decryption succeeds
        decryptCipher.init(Cipher.DECRYPT_MODE, secretKey, new IvParameterSpec(iv));

        byte[] decrypted = decryptCipher.doFinal(encrypted);
        String result = new String(decrypted, StandardCharsets.UTF_8);

        // Assert: the decrypted text matches the original plaintext
        assertEquals("Decrypted text should equal original plaintext", plaintext, result);
    }
}
