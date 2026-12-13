package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

import static org.junit.Assert.*;

public class EncryptionUtilities_createAesEncryptionCipher_16_SBTest {

    @Test
    public void testCreateAesEncryptionCipher() throws Exception {
        // Arrange – a 16‑byte key (AES‑128) and a simple plaintext
        String key = "0123456789abcdef";
        byte[] plain = "The quick brown fox".getBytes(StandardCharsets.UTF_8);

        // Act – obtain the encryption cipher from the utility class
        Cipher encryptCipher = EncryptionUtilities.createAesEncryptionCipher(key);

        // Assert – the cipher is correctly instantiated
        assertNotNull("Cipher should not be null", encryptCipher);
        // EncryptionUtilities creates a CBC cipher with PKCS5 padding, so we accept that exact transformation
        assertEquals("Cipher algorithm should be AES/CBC/PKCS5Padding",
                "AES/CBC/PKCS5Padding", encryptCipher.getAlgorithm());

        // Encrypt the plaintext
        byte[] cipherText = encryptCipher.doFinal(plain);
        assertNotNull("Cipher text should not be null", cipherText);
        assertTrue("Cipher text should be different from plain text",
                cipherText.length > 0 && !Arrays.equals(plain, cipherText));

        // Decrypt using a manually created AES decryption cipher with the same key and IV
        SecretKeySpec secretKey = new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "AES");
        Cipher decryptCipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        IvParameterSpec ivSpec = new IvParameterSpec(encryptCipher.getIV());
        decryptCipher.init(Cipher.DECRYPT_MODE, secretKey, ivSpec);
        byte[] recovered = decryptCipher.doFinal(cipherText);

        // Verify that the recovered plaintext matches the original
        assertArrayEquals("Decrypted data must match original plaintext", plain, recovered);
    }
}
