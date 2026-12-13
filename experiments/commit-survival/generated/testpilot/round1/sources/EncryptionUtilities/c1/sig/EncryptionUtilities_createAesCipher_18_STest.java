package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;

import javax.crypto.Cipher;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class EncryptionUtilities_createAesCipher_18_STest {

    @Test
    public void testCreateAesCipher() throws Exception {
        // A 16‑character key gives a 128‑bit AES key (most common default)
        String key = "mySecretKey12345";

        // Create an encrypting cipher and verify it is not null
        Cipher encryptCipher = EncryptionUtilities.createAesCipher(key, Cipher.ENCRYPT_MODE);
        assertNotNull("Encrypt cipher should not be null", encryptCipher);
        assertEquals("Cipher algorithm should be AES", "AES", encryptCipher.getAlgorithm().split("/")[0]);

        // Encrypt a known plaintext
        byte[] plain = "HelloWorld".getBytes(StandardCharsets.UTF_8);
        byte[] encrypted = encryptCipher.doFinal(plain);
        assertNotNull("Encrypted data should not be null", encrypted);
        assertFalse("Encrypted data should differ from plaintext", java.util.Arrays.equals(plain, encrypted));

        // Create a decrypting cipher with the same key and verify it can reverse the operation
        Cipher decryptCipher = EncryptionUtilities.createAesCipher(key, Cipher.DECRYPT_MODE);
        assertNotNull("Decrypt cipher should not be null", decryptCipher);
        assertEquals("Cipher algorithm should be AES", "AES", decryptCipher.getAlgorithm().split("/")[0]);

        byte[] decrypted = decryptCipher.doFinal(encrypted);
        assertArrayEquals("Decrypted data should match original plaintext", plain, decrypted);
    }
}
