package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import javax.crypto.spec.IvParameterSpec;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

public class EncryptionUtilities_createAesDecryptionCipher_17_SBTest {

    @Test
    public void testCreateAesDecryptionCipher() throws Exception {
        // Arrange: a 16‑byte key suitable for AES‑128
        String key = "0123456789abcdef";
        byte[] keyBytes = key.getBytes(StandardCharsets.UTF_8);
        SecretKeySpec secretKey = new SecretKeySpec(keyBytes, "AES");

        // The IV used by EncryptionUtilities.createAesDecryptionCipher is a zero‑filled 16‑byte array.
        // Use the same IV for the encryption side so that decryption works.
        IvParameterSpec zeroIv = new IvParameterSpec(new byte[16]);

        // Create a standard AES encryption cipher that matches the utility's defaults
        Cipher encryptCipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        encryptCipher.init(Cipher.ENCRYPT_MODE, secretKey, zeroIv);

        // Sample plaintext
        byte[] plain = "HelloWorld".getBytes(StandardCharsets.UTF_8);

        // Act: encrypt the plaintext
        byte[] cipherText = encryptCipher.doFinal(plain);

        // Use the utility method to obtain a decryption cipher
        Cipher decryptCipher = EncryptionUtilities.createAesDecryptionCipher(key);

        // Verify that the cipher reports the expected algorithm (CBC with PKCS5 padding)
        assertEquals("AES/CBC/PKCS5Padding", decryptCipher.getAlgorithm());

        // Act: decrypt the ciphertext
        byte[] decrypted = decryptCipher.doFinal(cipherText);

        // Assert: the decrypted bytes match the original plaintext
        assertArrayEquals(plain, decrypted);
    }
}
