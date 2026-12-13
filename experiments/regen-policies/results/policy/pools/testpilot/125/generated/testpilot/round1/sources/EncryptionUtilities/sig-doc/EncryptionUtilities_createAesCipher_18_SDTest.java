package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;

import javax.crypto.Cipher;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

import static org.junit.Assert.*;

public class EncryptionUtilities_createAesCipher_18_SDTest {

    @Test
    public void testCreateAesCipher() throws Exception {
        // Arrange – a reproducible key and some clear‑text data
        String key = "my‑test‑key‑12345";
        byte[] clearText = "The quick brown fox jumps over the lazy dog".getBytes(StandardCharsets.UTF_8);

        // Act – create an encrypting cipher, encrypt the data, then create a decrypting cipher
        Cipher encryptCipher = EncryptionUtilities.createAesCipher(key, Cipher.ENCRYPT_MODE);
        assertNotNull("Encrypt cipher should not be null", encryptCipher);
        assertEquals("Cipher algorithm must be AES/CBC/PKCS5Padding",
                "AES/CBC/PKCS5Padding", encryptCipher.getAlgorithm());

        byte[] ivFromEncrypt = encryptCipher.getIV();
        assertNotNull("IV must be initialised for encrypt cipher", ivFromEncrypt);
        assertEquals("IV length for AES should be 16 bytes", 16, ivFromEncrypt.length);

        byte[] cipherText = encryptCipher.doFinal(clearText);
        assertNotNull("Cipher text must not be null", cipherText);
        assertTrue("Cipher text must be different from clear text", !Arrays.equals(clearText, cipherText));

        Cipher decryptCipher = EncryptionUtilities.createAesCipher(key, Cipher.DECRYPT_MODE);
        assertNotNull("Decrypt cipher should not be null", decryptCipher);
        assertEquals("Cipher algorithm must be AES/CBC/PKCS5Padding",
                "AES/CBC/PKCS5Padding", decryptCipher.getAlgorithm());

        byte[] ivFromDecrypt = decryptCipher.getIV();
        assertNotNull("IV must be initialised for decrypt cipher", ivFromDecrypt);
        assertEquals("IV length for AES should be 16 bytes", 16, ivFromDecrypt.length);
        assertArrayEquals("IV derived from key must be identical for encrypt and decrypt ciphers",
                ivFromEncrypt, ivFromDecrypt);

        // Decrypt and verify round‑trip integrity
        byte[] recovered = decryptCipher.doFinal(cipherText);
        assertArrayEquals("Decrypted data must match original clear text", clearText, recovered);
    }
}
