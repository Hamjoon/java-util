package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class EncryptionUtilities_createAesDecryptionCipher_17_SDTest {

    @Test
    public void testCreateAesDecryptionCipher() throws Exception {
        // Arrange: a 16‑byte key (AES‑128) and a simple plaintext
        String key = "1234567890ABCDEF";               // 16 characters = 16 bytes in UTF‑8
        String plainText = "JUnitTestMessage";

        // Create a standard AES encryption cipher to produce ciphertext
        SecretKeySpec keySpec = new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "AES");
        Cipher encryptCipher = Cipher.getInstance("AES");
        encryptCipher.init(Cipher.ENCRYPT_MODE, keySpec);
        byte[] cipherText = encryptCipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));

        // Act: obtain the decryption cipher from the utility method under test
        Cipher decryptCipher = EncryptionUtilities.createAesDecryptionCipher(key);

        // Assert: the cipher is configured for AES and can correctly decrypt the ciphertext
        assertEquals("AES", decryptCipher.getAlgorithm());

        byte[] decryptedBytes = decryptCipher.doFinal(cipherText);
        String decryptedText = new String(decryptedBytes, StandardCharsets.UTF_8);
        assertEquals("Decrypted text should match original plaintext", plainText, decryptedText);
    }
}
