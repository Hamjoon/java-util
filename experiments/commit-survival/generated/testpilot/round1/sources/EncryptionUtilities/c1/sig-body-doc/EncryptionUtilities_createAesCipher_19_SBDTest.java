package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.security.MessageDigest;

import static org.junit.Assert.*;

public class EncryptionUtilities_createAesCipher_19_SBDTest {

    @Test
    public void testCreateAesCipher() throws Exception {
        // Prepare a deterministic 128‑bit key (16 bytes)
        byte[] keyBytes = new byte[16];
        for (int i = 0; i < keyBytes.length; i++) {
            keyBytes[i] = (byte) i;               // 0,1,2,...,15
        }
        Key key = new SecretKeySpec(keyBytes, "AES");

        // Create an encrypt‑mode cipher using the utility method
        Cipher encryptCipher = EncryptionUtilities.createAesCipher(key, Cipher.ENCRYPT_MODE);

        // Verify algorithm name
        assertEquals("AES/CBC/PKCS5Padding", encryptCipher.getAlgorithm());

        // Compute the expected IV (MD5 of the key bytes)
        MessageDigest md5 = MessageDigest.getInstance("MD5");
        byte[] expectedIv = md5.digest(keyBytes);

        // Verify that the cipher was initialised with the correct IV
        assertArrayEquals(expectedIv, encryptCipher.getIV());

        // Encrypt a sample plaintext
        byte[] plaintext = "TestMessage".getBytes(StandardCharsets.UTF_8);
        byte[] ciphertext = encryptCipher.doFinal(plaintext);

        // Create a decrypt‑mode cipher with the same key
        Cipher decryptCipher = EncryptionUtilities.createAesCipher(key, Cipher.DECRYPT_MODE);

        // Decrypt and verify round‑trip integrity
        byte[] recovered = decryptCipher.doFinal(ciphertext);
        assertArrayEquals(plaintext, recovered);
    }
}
