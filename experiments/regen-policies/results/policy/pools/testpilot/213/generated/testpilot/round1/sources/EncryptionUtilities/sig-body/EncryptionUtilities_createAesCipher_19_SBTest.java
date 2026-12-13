package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import javax.crypto.spec.IvParameterSpec;
import java.security.Key;
import java.security.MessageDigest;
import java.security.spec.AlgorithmParameterSpec;

/**
 * Tests for {@link EncryptionUtilities#createAesCipher(Key, int)}.
 */
public class EncryptionUtilities_createAesCipher_19_SBTest {

    @Test
    public void testCreateAesCipher() throws Exception {
        // ----- Arrange -----
        // Use a deterministic 16‑byte key (AES‑128)
        byte[] keyBytes = new byte[16];
        for (int i = 0; i < keyBytes.length; i++) {
            keyBytes[i] = (byte) i;
        }
        Key key = new SecretKeySpec(keyBytes, "AES");

        // Expected IV = MD5(keyBytes)
        MessageDigest md5 = MessageDigest.getInstance("MD5");
        byte[] expectedIv = md5.digest(keyBytes);

        // ----- Act -----
        Cipher encryptCipher = EncryptionUtilities.createAesCipher(key, Cipher.ENCRYPT_MODE);
        Cipher decryptCipher = EncryptionUtilities.createAesCipher(key, Cipher.DECRYPT_MODE);

        // ----- Assert -----
        // 1. Cipher algorithm must be the expected one
        assertEquals("AES/CBC/PKCS5Padding", encryptCipher.getAlgorithm());

        // 2. IV used by the cipher must match the MD5‑derived IV
        AlgorithmParameterSpec encryptSpec = encryptCipher.getParameters().getParameterSpec(IvParameterSpec.class);
        assertTrue(encryptSpec instanceof IvParameterSpec);
        byte[] actualIv = ((IvParameterSpec) encryptSpec).getIV();
        assertArrayEquals("IV derived from key does not match expected MD5 hash", expectedIv, actualIv);

        // 3. The decrypt cipher must use the same IV
        AlgorithmParameterSpec decryptSpec = decryptCipher.getParameters().getParameterSpec(IvParameterSpec.class);
        byte[] decryptIv = ((IvParameterSpec) decryptSpec).getIV();
        assertArrayEquals("Decrypt cipher IV differs from encrypt cipher IV", actualIv, decryptIv);

        // 4. Functional test – encrypt then decrypt a sample payload
        String plainText = "The quick brown fox jumps over the lazy dog";
        byte[] plainBytes = plainText.getBytes("UTF-8");

        byte[] encrypted = encryptCipher.doFinal(plainBytes);
        assertNotNull("Encrypted data should not be null", encrypted);
        assertThat("Encrypted data should be different from plaintext", encrypted, Matchers.not(Matchers.equalTo(plainBytes)));

        byte[] decrypted = decryptCipher.doFinal(encrypted);
        assertArrayEquals("Decrypted data does not match original plaintext", plainBytes, decrypted);
    }
}
