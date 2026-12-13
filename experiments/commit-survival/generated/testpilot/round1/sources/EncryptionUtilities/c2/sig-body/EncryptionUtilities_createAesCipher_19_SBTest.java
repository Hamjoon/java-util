package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.security.MessageDigest;
import java.util.Arrays;

import static org.junit.Assert.*;

public class EncryptionUtilities_createAesCipher_19_SBTest {

    @Test
    public void testCreateAesCipher() throws Exception {
        // ----- Arrange -----
        // deterministic 16‑byte key (AES‑128)
        byte[] keyBytes = new byte[16];
        for (int i = 0; i < keyBytes.length; i++) {
            keyBytes[i] = (byte) i;               // 0,1,2,...,15
        }
        SecretKeySpec key = new SecretKeySpec(keyBytes, "AES");

        // Expected IV = MD5(keyBytes)
        MessageDigest md5 = MessageDigest.getInstance("MD5");
        byte[] expectedIv = md5.digest(keyBytes);

        // Sample plaintext
        byte[] plain = "JUnitTestData".getBytes("UTF-8");

        // ----- Act -----
        // Create encrypting cipher
        Cipher encryptCipher = EncryptionUtilities.createAesCipher(key, Cipher.ENCRYPT_MODE);

        // Verify algorithm and IV
        assertEquals("AES/CBC/PKCS5Padding", encryptCipher.getAlgorithm());
        assertArrayEquals(expectedIv, encryptCipher.getIV());

        // Perform encryption
        byte[] cipherText = encryptCipher.doFinal(plain);

        // Create decrypting cipher
        Cipher decryptCipher = EncryptionUtilities.createAesCipher(key, Cipher.DECRYPT_MODE);

        // Verify that the decrypting cipher uses the same IV (CBC mode requires identical IV)
        assertArrayEquals(expectedIv, decryptCipher.getIV());

        // Perform decryption
        byte[] recovered = decryptCipher.doFinal(cipherText);

        // ----- Assert -----
        assertArrayEquals("Decrypted data must match original plaintext", plain, recovered);
    }
}
