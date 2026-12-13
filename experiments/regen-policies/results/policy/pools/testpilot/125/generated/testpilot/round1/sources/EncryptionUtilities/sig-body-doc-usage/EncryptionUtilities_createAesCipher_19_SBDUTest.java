package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import javax.crypto.spec.IvParameterSpec;
import java.security.Key;
import java.security.MessageDigest;
import java.security.spec.AlgorithmParameterSpec;

public class EncryptionUtilities_createAesCipher_19_SBDUTest {

    @Test
    public void testCreateAesCipher() throws Exception {
        // ----- Arrange -------------------------------------------------------
        String password = "testPassword123";
        // Derive a 128‑bit AES key from the MD5 hash of the password (16 bytes)
        MessageDigest md5 = MessageDigest.getInstance("MD5");
        byte[] keyBytes = md5.digest(password.getBytes("UTF-8"));
        Key aesKey = new SecretKeySpec(keyBytes, "AES");

        // ----- Act -----------------------------------------------------------
        Cipher encryptCipher = EncryptionUtilities.createAesCipher(aesKey, Cipher.ENCRYPT_MODE);
        Cipher decryptCipher = EncryptionUtilities.createAesCipher(aesKey, Cipher.DECRYPT_MODE);

        // ----- Assert --------------------------------------------------------
        // 1. Cipher algorithm must be AES/CBC/PKCS5Padding
        assertEquals("AES/CBC/PKCS5Padding", encryptCipher.getAlgorithm());
        assertEquals("AES/CBC/PKCS5Padding", decryptCipher.getAlgorithm());

        // 2. IV derived from the key must be identical for both ciphers
        AlgorithmParameterSpec encSpec = encryptCipher.getParameters().getParameterSpec(IvParameterSpec.class);
        AlgorithmParameterSpec decSpec = decryptCipher.getParameters().getParameterSpec(IvParameterSpec.class);
        assertTrue(encSpec instanceof IvParameterSpec);
        assertTrue(decSpec instanceof IvParameterSpec);
        byte[] encIv = ((IvParameterSpec) encSpec).getIV();
        byte[] decIv = ((IvParameterSpec) decSpec).getIV();
        assertArrayEquals(encIv, decIv);

        // 3. Encryption followed by decryption must yield the original plaintext
        String plainText = "Hello World! This is a test.";
        byte[] plainBytes = plainText.getBytes("UTF-8");

        byte[] encrypted = encryptCipher.doFinal(plainBytes);
        // Ensure ciphertext differs from plaintext
        assertThat(encrypted, not(equalTo(plainBytes)));

        byte[] decrypted = decryptCipher.doFinal(encrypted);
        assertArrayEquals("Decrypted bytes must match original plaintext", plainBytes, decrypted);
        assertEquals("Decrypted string must match original", plainText, new String(decrypted, "UTF-8"));
    }
}
