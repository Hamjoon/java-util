package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.security.MessageDigest;
import java.util.Arrays;
import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

public class EncryptionUtilities_createAesCipher_19_SBTest {

    @Test
    public void testCreateAesCipher() throws Exception {
        // ----- Arrange -----
        // a deterministic 16‑byte AES key
        byte[] keyBytes = new byte[16];
        for (int i = 0; i < keyBytes.length; i++) {
            keyBytes[i] = (byte) i;               // 0,1,2,...,15
        }
        SecretKeySpec key = new SecretKeySpec(keyBytes, "AES");

        // Expected IV = MD5(keyBytes)
        MessageDigest md5 = MessageDigest.getInstance("MD5");
        byte[] expectedIv = md5.digest(keyBytes);

        // ----- Act (encryption) -----
        Cipher encryptCipher = EncryptionUtilities.createAesCipher(key, Cipher.ENCRYPT_MODE);

        // ----- Assert (cipher properties) -----
        assertEquals("AES/CBC/PKCS5Padding", encryptCipher.getAlgorithm());
        assertArrayEquals("IV must be MD5 of the key", expectedIv, encryptCipher.getIV());

        // ----- Encrypt a known plaintext -----
        byte[] plain = "JUnitTestMessage".getBytes(StandardCharsets.UTF_8);
        byte[] cipherText = encryptCipher.doFinal(plain);
        assertNotNull(cipherText);
        assertTrue("Cipher text must differ from plain text", !Arrays.equals(plain, cipherText));

        // ----- Act (decryption) -----
        Cipher decryptCipher = EncryptionUtilities.createAesCipher(key, Cipher.DECRYPT_MODE);
        assertArrayEquals("Decryption IV must match encryption IV", expectedIv, decryptCipher.getIV());

        // ----- Decrypt and verify -----
        byte[] recovered = decryptCipher.doFinal(cipherText);
        assertArrayEquals("Decrypted bytes must equal original plaintext", plain, recovered);
    }
}
