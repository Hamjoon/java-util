package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.security.Key;
import java.security.MessageDigest;

import static org.junit.Assert.*;

public class EncryptionUtilities_createAesCipher_19_SBDTest {

    @Test
    public void testCreateAesCipher() throws Exception {
        // Prepare a deterministic 16‑byte AES key
        byte[] keyBytes = new byte[16];
        for (int i = 0; i < keyBytes.length; i++) {
            keyBytes[i] = (byte) i;   // 0,1,2,...,15
        }
        Key key = new SecretKeySpec(keyBytes, "AES");

        // Compute the expected IV: MD5(keyBytes)
        MessageDigest md = MessageDigest.getInstance("MD5");
        md.update(keyBytes);
        byte[] expectedIv = md.digest();

        // ---- Test ENCRYPT mode ----
        Cipher encryptCipher = EncryptionUtilities.createAesCipher(key, Cipher.ENCRYPT_MODE);
        assertEquals("AES/CBC/PKCS5Padding", encryptCipher.getAlgorithm());
        assertArrayEquals("IV for ENCRYPT mode must match MD5 of key", expectedIv, encryptCipher.getIV());

        // ---- Test DECRYPT mode ----
        Cipher decryptCipher = EncryptionUtilities.createAesCipher(key, Cipher.DECRYPT_MODE);
        assertEquals("AES/CBC/PKCS5Padding", decryptCipher.getAlgorithm());
        assertArrayEquals("IV for DECRYPT mode must match MD5 of key", expectedIv, decryptCipher.getIV());
    }
}
