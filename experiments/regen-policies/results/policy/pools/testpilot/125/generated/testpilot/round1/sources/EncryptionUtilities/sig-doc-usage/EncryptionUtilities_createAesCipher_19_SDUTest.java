package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class EncryptionUtilities_createAesCipher_19_SDUTest {

    @Test
    public void testCreateAesCipher() throws Exception {
        // Arrange – a deterministic 128‑bit key
        byte[] keyBytes = "0123456789abcdef".getBytes(StandardCharsets.UTF_8);
        SecretKeySpec key = new SecretKeySpec(keyBytes, "AES");

        // Act – create encrypt and decrypt ciphers
        Cipher encryptCipher = EncryptionUtilities.createAesCipher(key, Cipher.ENCRYPT_MODE);
        Cipher decryptCipher = EncryptionUtilities.createAesCipher(key, Cipher.DECRYPT_MODE);

        // Assert – basic sanity checks
        assertNotNull("Encrypt cipher should not be null", encryptCipher);
        assertNotNull("Decrypt cipher should not be null", decryptCipher);
        assertEquals("Cipher algorithm should be AES/CBC/PKCS5Padding",
                "AES/CBC/PKCS5Padding", encryptCipher.getAlgorithm());

        // Encrypt a known plaintext
        String plainText = "The quick brown fox jumps over the lazy dog";
        byte[] plainBytes = plainText.getBytes(StandardCharsets.UTF_8);
        byte[] cipherBytes = encryptCipher.doFinal(plainBytes);
        assertNotNull("Cipher text should not be null", cipherBytes);
        assertFalse("Cipher text should differ from plain text", java.util.Arrays.equals(plainBytes, cipherBytes));

        // Decrypt and verify round‑trip
        byte[] recoveredBytes = decryptCipher.doFinal(cipherBytes);
        assertArrayEquals("Decrypted bytes must match original plaintext", plainBytes, recoveredBytes);
        String recoveredText = new String(recoveredBytes, StandardCharsets.UTF_8);
        assertEquals("Decrypted string must equal original", plainText, recoveredText);
    }
}
