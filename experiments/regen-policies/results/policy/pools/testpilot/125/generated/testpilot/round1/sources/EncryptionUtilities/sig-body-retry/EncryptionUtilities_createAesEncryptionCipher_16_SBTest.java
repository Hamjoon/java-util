package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.AlgorithmParameters;

import static org.junit.Assert.*;

public class EncryptionUtilities_createAesEncryptionCipher_16_SBTest {

    @Test
    public void testCreateAesEncryptionCipher() throws Exception {
        // Arrange – a 16‑byte key (AES‑128) and a simple plaintext
        String key = "0123456789ABCDEF";
        byte[] plain = "HelloWorld".getBytes(StandardCharsets.UTF_8);

        // Act – obtain the encryption cipher from the utility class
        Cipher encryptCipher = EncryptionUtilities.createAesEncryptionCipher(key);
        assertNotNull("Cipher should not be null", encryptCipher);
        // The algorithm string normally includes mode/padding, e.g. "AES/ECB/PKCS5Padding"
        assertTrue("Cipher algorithm should contain AES", encryptCipher.getAlgorithm().contains("AES"));

        // The cipher must be initialised for encryption; we verify this indirectly by encrypting
        byte[] encrypted = encryptCipher.doFinal(plain);
        assertNotNull("Encrypted data should not be null", encrypted);
        assertTrue("Encrypted data should be longer than plaintext (due to padding)", encrypted.length > plain.length);

        // Verify that the ciphertext can be decrypted with a manually built AES decryption cipher
        SecretKeySpec secretKey = new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "AES");
        Cipher decryptCipher = Cipher.getInstance(encryptCipher.getAlgorithm());

        // If the encryption cipher uses an IV (e.g., CBC mode), reuse the same IV for decryption.
        AlgorithmParameters params = encryptCipher.getParameters();
        if (params != null) {
            IvParameterSpec iv = params.getParameterSpec(IvParameterSpec.class);
            decryptCipher.init(Cipher.DECRYPT_MODE, secretKey, iv);
        } else {
            // No IV required (e.g., ECB mode)
            decryptCipher.init(Cipher.DECRYPT_MODE, secretKey);
        }

        byte[] decrypted = decryptCipher.doFinal(encrypted);
        assertArrayEquals("Decrypted data must match original plaintext", plain, decrypted);
    }
}
