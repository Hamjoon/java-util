package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

import static org.junit.Assert.*;

public class EncryptionUtilities_createAesEncryptionCipher_16_SBDTest {

    @Test
    public void testCreateAesEncryptionCipher() throws Exception {
        // A 16‑character key gives a 128‑bit AES key
        String key = "0123456789abcdef";

        // Create the encryption cipher via the method under test
        Cipher encryptCipher = EncryptionUtilities.createAesEncryptionCipher(key);
        assertNotNull("Cipher should not be null", encryptCipher);
        // The algorithm string should start with "AES" (e.g., "AES/ECB/PKCS5Padding")
        assertTrue("Cipher algorithm should start with AES",
                encryptCipher.getAlgorithm().startsWith("AES"));

        // Encrypt a sample payload
        byte[] plain = "TestMessage".getBytes(StandardCharsets.UTF_8);
        byte[] cipherText = encryptCipher.doFinal(plain);
        assertNotNull("Ciphertext should not be null", cipherText);
        assertFalse("Ciphertext must differ from plaintext",
                Arrays.equals(plain, cipherText));

        // Build a matching decryption cipher manually (using the same key and algorithm)
        SecretKeySpec secretKey = new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "AES");
        Cipher decryptCipher = Cipher.getInstance(encryptCipher.getAlgorithm());

        // If the algorithm uses an IV (e.g., CBC), supply the same IV that was used for encryption.
        // For ECB mode getIV() returns null, which is fine.
        byte[] iv = encryptCipher.getIV();
        if (iv != null) {
            IvParameterSpec ivSpec = new IvParameterSpec(iv);
            decryptCipher.init(Cipher.DECRYPT_MODE, secretKey, ivSpec);
        } else {
            decryptCipher.init(Cipher.DECRYPT_MODE, secretKey);
        }

        // Decrypt and verify we get the original plaintext back
        byte[] recovered = decryptCipher.doFinal(cipherText);
        assertArrayEquals("Decrypted data must match the original plaintext", plain, recovered);
    }
}
