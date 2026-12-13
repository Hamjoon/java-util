package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import org.hamcrest.Matchers;

import javax.crypto.Cipher;
import java.nio.charset.StandardCharsets;

public class EncryptionUtilities_createAesEncryptionCipher_16_SBUTest {

    @Test
    public void testCreateAesEncryptionCipher() throws Exception {
        // Arrange
        String key = "testPassword";

        // Act – create encryption and decryption ciphers
        Cipher encryptCipher = EncryptionUtilities.createAesEncryptionCipher(key);
        Cipher decryptCipher = EncryptionUtilities.createAesDecryptionCipher(key);

        // Assert – basic non‑null checks and algorithm name
        assertNotNull("Encryption cipher should not be null", encryptCipher);
        assertNotNull("Decryption cipher should not be null", decryptCipher);
        assertEquals("AES/CBC/PKCS5Padding", encryptCipher.getAlgorithm());
        assertEquals("AES/CBC/PKCS5Padding", decryptCipher.getAlgorithm());

        // Prepare test data
        byte[] plainText = "The quick brown fox jumps over the lazy dog".getBytes(StandardCharsets.UTF_8);

        // Encrypt
        byte[] encrypted = encryptCipher.doFinal(plainText);
        assertNotNull("Encrypted data should not be null", encrypted);
        assertThat("Encrypted data should have positive length", encrypted.length, Matchers.greaterThan(0));

        // Decrypt
        byte[] decrypted = decryptCipher.doFinal(encrypted);
        assertNotNull("Decrypted data should not be null", decrypted);

        // Verify round‑trip integrity
        assertArrayEquals("Decrypted data must match original plaintext", plainText, decrypted);
    }
}
