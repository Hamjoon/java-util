package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import javax.crypto.Cipher;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link EncryptionUtilities#createAesDecryptionCipher(String)}.
 */
public class EncryptionUtilities_createAesDecryptionCipher_17_SUTest {

    @Test
    public void testCreateAesDecryptionCipher() throws Exception {
        // Arrange – a deterministic password and a known plaintext
        String password = "TestPassword-123!@#";
        byte[] plainText = "The quick brown fox jumps over the lazy dog".getBytes(StandardCharsets.UTF_8);

        // Act – create an encryption cipher and a decryption cipher using the same password
        Cipher encryptCipher = EncryptionUtilities.createAesEncryptionCipher(password);
        Cipher decryptCipher = EncryptionUtilities.createAesDecryptionCipher(password);

        // Assert – both ciphers should be AES based
        assertThat(encryptCipher.getAlgorithm(), Matchers.startsWith("AES"));
        assertThat(decryptCipher.getAlgorithm(), Matchers.startsWith("AES"));

        // Encrypt the plaintext
        byte[] encrypted = encryptCipher.doFinal(plainText);

        // Decrypt the ciphertext
        byte[] decrypted = decryptCipher.doFinal(encrypted);

        // The decrypted bytes must match the original plaintext
        assertArrayEquals("Decrypted data should equal the original plaintext", plainText, decrypted);
    }
}
