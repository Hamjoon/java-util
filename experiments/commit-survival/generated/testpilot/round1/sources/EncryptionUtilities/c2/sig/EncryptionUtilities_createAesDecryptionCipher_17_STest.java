package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link EncryptionUtilities#createAesDecryptionCipher(String)}.
 */
public class EncryptionUtilities_createAesDecryptionCipher_17_STest {

    @Test
    public void testCreateAesDecryptionCipher() throws Exception {
        // Arrange: a 16‑byte (128‑bit) key and a simple plaintext.
        final String key = "0123456789abcdef";               // 16 chars → 16 bytes (AES‑128)
        final String plainText = "HelloWorld";

        // Build an encryption cipher manually using the same key.
        byte[] keyBytes = key.getBytes(StandardCharsets.UTF_8);
        SecretKeySpec secretKey = new SecretKeySpec(keyBytes, "AES");
        Cipher encryptCipher = Cipher.getInstance("AES");
        encryptCipher.init(Cipher.ENCRYPT_MODE, secretKey);

        // Act: encrypt the plaintext.
        byte[] cipherText = encryptCipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));

        // Obtain the decryption cipher from the method under test.
        Cipher decryptCipher = EncryptionUtilities.createAesDecryptionCipher(key);

        // Decrypt the ciphertext.
        byte[] decryptedBytes = decryptCipher.doFinal(cipherText);
        String decryptedText = new String(decryptedBytes, StandardCharsets.UTF_8);

        // Assert: the decrypted text matches the original plaintext.
        assertEquals("Decrypted text should equal the original plaintext", plainText, decryptedText);
    }
}
