package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class EncryptionUtilities_createAesDecryptionCipher_17_SBTest {

    @Test
    public void testCreateAesDecryptionCipher() throws Exception {
        // Arrange – a 16‑byte key (AES‑128) and a simple plaintext
        String key = "0123456789abcdef";
        byte[] keyBytes = key.getBytes(StandardCharsets.UTF_8);
        SecretKeySpec secretKey = new SecretKeySpec(keyBytes, "AES");

        byte[] plain = "HelloWorld".getBytes(StandardCharsets.UTF_8);

        // Act – create the decryption cipher first so we can reuse its configuration
        Cipher decryptCipher = EncryptionUtilities.createAesDecryptionCipher(key);
        String algorithm = decryptCipher.getAlgorithm();               // e.g. "AES/CBC/PKCS5Padding"
        IvParameterSpec iv = null;
        // If the algorithm uses an IV (CBC, GCM, …) retrieve it from the already‑initialized cipher
        try {
            iv = decryptCipher.getParameters()
                             .getParameterSpec(IvParameterSpec.class);
        } catch (Exception ignored) {
            // No IV required (e.g. ECB mode)
        }

        // Build an encryption cipher that mirrors the decryption cipher's configuration
        Cipher encryptCipher = Cipher.getInstance(algorithm);
        if (iv != null) {
            encryptCipher.init(Cipher.ENCRYPT_MODE, secretKey, iv);
        } else {
            encryptCipher.init(Cipher.ENCRYPT_MODE, secretKey);
        }

        // Encrypt the plaintext
        byte[] cipherText = encryptCipher.doFinal(plain);

        // Decrypt using the cipher returned by the method under test
        byte[] decrypted = decryptCipher.doFinal(cipherText);

        // Assert – the decrypted bytes match the original plaintext
        assertArrayEquals("Decrypted data should equal original plaintext", plain, decrypted);

        // Additionally verify that the returned Cipher is configured for AES
        assertEquals("Cipher algorithm should be AES", "AES", decryptCipher.getAlgorithm().split("/")[0]);
    }
}
