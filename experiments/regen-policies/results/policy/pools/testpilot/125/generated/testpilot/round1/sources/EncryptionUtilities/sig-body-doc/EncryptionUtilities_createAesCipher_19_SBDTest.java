package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import javax.crypto.spec.IvParameterSpec;
import java.security.Key;
import java.security.MessageDigest;
import java.util.Arrays;

import static org.junit.Assert.*;

public class EncryptionUtilities_createAesCipher_19_SBDTest {

    @Test
    public void testCreateAesCipher() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // deterministic 16‑byte key (AES‑128)
        byte[] keyBytes = new byte[16];
        for (int i = 0; i < keyBytes.length; i++) {
            keyBytes[i] = (byte) i;               // 0,1,2,...,15
        }
        Key key = new SecretKeySpec(keyBytes, "AES");

        // Expected IV = MD5(keyBytes)
        MessageDigest md5 = MessageDigest.getInstance("MD5");
        byte[] expectedIv = md5.digest(keyBytes);

        // Sample plaintext
        byte[] plain = "JUnitTestPayload".getBytes("UTF-8");

        // ----- Act -----------------------------------------------------------
        // Create cipher for encryption
        Cipher encryptCipher = EncryptionUtilities.createAesCipher(key, Cipher.ENCRYPT_MODE);

        // Verify algorithm name
        assertEquals("AES/CBC/PKCS5Padding", encryptCipher.getAlgorithm());

        // Verify IV derived from the key
        IvParameterSpec ivSpecEnc = encryptCipher.getParameters()
                .getParameterSpec(IvParameterSpec.class);
        assertArrayEquals("IV must be MD5 of the key", expectedIv, ivSpecEnc.getIV());

        // Perform encryption
        byte[] cipherText = encryptCipher.doFinal(plain);
        assertNotNull(cipherText);
        assertFalse("Cipher text must differ from plain text", Arrays.equals(plain, cipherText));

        // Create cipher for decryption (should recompute the same IV)
        Cipher decryptCipher = EncryptionUtilities.createAesCipher(key, Cipher.DECRYPT_MODE);
        IvParameterSpec ivSpecDec = decryptCipher.getParameters()
                .getParameterSpec(IvParameterSpec.class);
        assertArrayEquals("Decryption IV must match encryption IV", expectedIv, ivSpecDec.getIV());

        // Perform decryption
        byte[] recovered = decryptCipher.doFinal(cipherText);
        assertArrayEquals("Decrypted data must equal original plaintext", plain, recovered);
    }
}
