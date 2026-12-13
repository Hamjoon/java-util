package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class EncryptionUtilities_createAesDecryptionCipher_17_SDTest {

    @Test
    public void testCreateAesDecryptionCipher() throws Exception {
        // Arrange: a 16‑byte key (AES‑128) and a simple plaintext
        String key = "1234567890ABCDEF";               // 16 characters = 16 bytes in UTF‑8
        String plainText = "JUnitTestMessage";

        // The utility creates a cipher with AES/CBC/PKCS5Padding and a zero IV.
        // Replicate the same settings for the encryption side so that decryption works.
        SecretKeySpec keySpec = new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "AES");
        IvParameterSpec zeroIv = new IvParameterSpec(new byte[16]); // 16‑byte zero IV

        Cipher encryptCipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        encryptCipher.init(Cipher.ENCRYPT_MODE, keySpec, zeroIv);
        byte[] cipherText = encryptCipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));

        // Act: obtain the decryption cipher from the utility method under test
        Cipher decryptCipher = EncryptionUtilities.createAesDecryptionCipher(key);

        // Assert: the cipher is configured for AES/CBC/PKCS5Padding and can correctly decrypt
        assertEquals("AES/CBC/PKCS5Padding", decryptCipher.getAlgorithm());

        byte[] decryptedBytes = decryptCipher.doFinal(cipherText);
        String decryptedText = new String(decryptedBytes, StandardCharsets.UTF_8);
        assertEquals("Decrypted text should match original plaintext", plainText, decryptedText);
    }
}
