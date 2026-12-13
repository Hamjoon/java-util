package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import javax.crypto.Cipher;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

public class EncryptionUtilities_createAesCipher_18_STest {

    @Test
    public void testCreateAesCipher() throws Exception {
        // Arrange: a 16‑character key (128‑bit AES) and a simple plaintext
        String key = "0123456789abcdef";
        byte[] plain = "HelloWorld".getBytes(StandardCharsets.UTF_8);

        // Act: create encrypt and decrypt ciphers using the utility method
        Cipher encryptCipher = EncryptionUtilities.createAesCipher(key, Cipher.ENCRYPT_MODE);
        Cipher decryptCipher = EncryptionUtilities.createAesCipher(key, Cipher.DECRYPT_MODE);

        // Assert: the ciphers are non‑null and use the AES algorithm
        assertNotNull("Encrypt cipher should not be null", encryptCipher);
        assertNotNull("Decrypt cipher should not be null", decryptCipher);
        assertEquals("Cipher algorithm should be AES", "AES", encryptCipher.getAlgorithm());
        assertEquals("Cipher algorithm should be AES", "AES", decryptCipher.getAlgorithm());

        // Act: encrypt then decrypt the data
        byte[] encrypted = encryptCipher.doFinal(plain);
        byte[] decrypted = decryptCipher.doFinal(encrypted);

        // Assert: the round‑trip returns the original plaintext
        assertArrayEquals("Decrypted data should match original plaintext", plain, decrypted);
    }
}
