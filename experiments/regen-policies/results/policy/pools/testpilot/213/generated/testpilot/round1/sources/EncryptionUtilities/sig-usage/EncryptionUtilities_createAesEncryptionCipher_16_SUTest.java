package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;

import javax.crypto.Cipher;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

import static org.junit.Assert.*;

public class EncryptionUtilities_createAesEncryptionCipher_16_SUTest {

    @Test
    public void testCreateAesEncryptionCipher() throws Exception {
        // Arrange
        String key = "mySecretPassword";

        // Act – create the encryption cipher
        Cipher encryptCipher = EncryptionUtilities.createAesEncryptionCipher(key);

        // Assert – basic non‑null checks
        assertNotNull("Cipher should not be null", encryptCipher);
        assertEquals("Cipher algorithm must be AES/CBC/PKCS5Padding",
                "AES/CBC/PKCS5Padding", encryptCipher.getAlgorithm());

        // Compute the expected IV (MD5 of the key, first 16 bytes)
        MessageDigest md5 = MessageDigest.getInstance("MD5");
        byte[] expectedIv = md5.digest(key.getBytes(StandardCharsets.UTF_8));

        // Assert – IV derived from the key matches the implementation's IV
        assertArrayEquals("IV must be derived from MD5(key)", expectedIv, encryptCipher.getIV());

        // Verify that the cipher can actually encrypt data
        byte[] plain = "Hello, EncryptionUtilities!".getBytes(StandardCharsets.UTF_8);
        byte[] encrypted = encryptCipher.doFinal(plain);
        assertNotNull("Encrypted data must not be null", encrypted);
        assertTrue("Encrypted data should be longer than plain text due to padding",
                encrypted.length > plain.length);

        // Decrypt with the corresponding decryption cipher to ensure round‑trip works
        Cipher decryptCipher = EncryptionUtilities.createAesDecryptionCipher(key);
        byte[] decrypted = decryptCipher.doFinal(encrypted);
        assertArrayEquals("Decrypted data must match original plaintext", plain, decrypted);
    }
}
