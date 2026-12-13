package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

public class EncryptionUtilities_createAesEncryptionCipher_16_STest {

    @Test
    public void testCreateAesEncryptionCipher() throws Exception {
        // Arrange: a 16‑byte key (128‑bit AES) and a sample plaintext
        String key = "1234567890ABCDEF";               // 16 characters = 16 bytes
        byte[] plaintext = "HelloWorld".getBytes(StandardCharsets.UTF_8);

        // Act: create the encryption cipher via the utility method
        Cipher encryptCipher = EncryptionUtilities.createAesEncryptionCipher(key);

        // Assert: basic sanity checks on the returned Cipher
        assertNotNull("Cipher should not be null", encryptCipher);
        assertEquals("Cipher algorithm should be AES", "AES", encryptCipher.getAlgorithm());

        // Encrypt the plaintext
        byte[] encrypted = encryptCipher.doFinal(plaintext);
        assertNotNull("Encrypted data should not be null", encrypted);
        assertFalse("Encrypted data should differ from plaintext",
                java.util.Arrays.equals(plaintext, encrypted));

        // Decrypt using a manually created AES cipher with the same key
        Cipher decryptCipher = Cipher.getInstance("AES");
        SecretKeySpec secretKey = new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "AES");
        decryptCipher.init(Cipher.DECRYPT_MODE, secretKey);
        byte[] decrypted = decryptCipher.doFinal(encrypted);

        // Verify that decryption restores the original plaintext
        assertArrayEquals("Decrypted data must match original plaintext", plaintext, decrypted);
    }
}
