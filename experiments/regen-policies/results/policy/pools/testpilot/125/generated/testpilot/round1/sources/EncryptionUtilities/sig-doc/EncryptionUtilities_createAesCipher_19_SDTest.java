package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class EncryptionUtilities_createAesCipher_19_SDTest {

    @Test
    public void testCreateAesCipher() throws Exception {
        // Prepare a deterministic 128‑bit AES key
        byte[] keyBytes = new byte[16];
        for (int i = 0; i < keyBytes.length; i++) {
            keyBytes[i] = (byte) i;               // 0,1,2,...,15
        }
        SecretKeySpec key = new SecretKeySpec(keyBytes, "AES");

        // Create an encrypting cipher
        Cipher encryptCipher = EncryptionUtilities.createAesCipher(key, Cipher.ENCRYPT_MODE);
        assertNotNull("Encrypt cipher should not be null", encryptCipher);
        assertEquals("Cipher algorithm must be AES/CBC/PKCS5Padding",
                "AES/CBC/PKCS5Padding", encryptCipher.getAlgorithm());

        // Verify that an IV was generated (CBC mode requires an IV)
        byte[] iv = encryptCipher.getIV();
        assertNotNull("IV should be derived from the key and not be null", iv);
        assertEquals("IV length for AES should be 16 bytes", 16, iv.length);

        // Encrypt a sample plaintext
        byte[] plain = "TestMessage12345".getBytes(StandardCharsets.UTF_8);
        byte[] cipherText = encryptCipher.doFinal(plain);
        assertNotNull("Cipher text must not be null", cipherText);
        assertFalse("Cipher text should differ from plain text", java.util.Arrays.equals(plain, cipherText));

        // Create a decrypting cipher
        Cipher decryptCipher = EncryptionUtilities.createAesCipher(key, Cipher.DECRYPT_MODE);
        assertNotNull("Decrypt cipher should not be null", decryptCipher);
        assertEquals("Cipher algorithm must be AES/CBC/PKCS5Padding",
                "AES/CBC/PKCS5Padding", decryptCipher.getAlgorithm());

        // Decrypt and verify round‑trip
        byte[] recovered = decryptCipher.doFinal(cipherText);
        assertArrayEquals("Decrypted data must match original plaintext", plain, recovered);
    }
}
