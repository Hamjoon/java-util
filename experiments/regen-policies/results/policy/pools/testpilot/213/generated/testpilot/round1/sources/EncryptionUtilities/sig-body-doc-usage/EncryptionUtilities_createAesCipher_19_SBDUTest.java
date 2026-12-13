package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.security.MessageDigest;
import java.util.Arrays;

import static org.junit.Assert.*;

public class EncryptionUtilities_createAesCipher_19_SBDUTest {

    @Test
    public void testCreateAesCipher() throws Exception {
        // ----- Arrange -----
        // 16‑byte key for AES‑128
        byte[] keyBytes = "testpassword1234".getBytes(StandardCharsets.UTF_8);
        Key key = new SecretKeySpec(keyBytes, "AES");

        // Expected IV = MD5(keyBytes)
        MessageDigest md = MessageDigest.getInstance("MD5");
        md.update(keyBytes);
        byte[] expectedIv = md.digest();

        // Sample plaintext
        byte[] plain = "Hello World!".getBytes(StandardCharsets.UTF_8);

        // ----- Act -----
        // Create encryption cipher
        Cipher encryptCipher = EncryptionUtilities.createAesCipher(key, Cipher.ENCRYPT_MODE);
        // Create decryption cipher
        Cipher decryptCipher = EncryptionUtilities.createAesCipher(key, Cipher.DECRYPT_MODE);

        // ----- Assert -----
        // Verify algorithm and mode
        assertEquals("AES/CBC/PKCS5Padding", encryptCipher.getAlgorithm());

        // Verify IV derived from key matches expectation
        assertArrayEquals(expectedIv, encryptCipher.getIV());
        assertArrayEquals(expectedIv, decryptCipher.getIV());

        // Perform a round‑trip encryption/decryption
        byte[] encrypted = encryptCipher.doFinal(plain);
        byte[] decrypted = decryptCipher.doFinal(encrypted);

        // Verify that decryption restores the original plaintext
        assertArrayEquals(plain, decrypted);
    }
}
