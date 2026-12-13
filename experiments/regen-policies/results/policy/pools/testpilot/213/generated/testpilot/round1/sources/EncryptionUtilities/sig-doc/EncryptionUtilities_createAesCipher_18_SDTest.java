package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import javax.crypto.Cipher;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

public class EncryptionUtilities_createAesCipher_18_SDTest {

    @Test
    public void testCreateAesCipher() throws Exception {
        // Arrange
        String key = "my-secret-key-123";
        String plainText = "Hello World!";

        // Act – create encrypt cipher and encrypt data
        Cipher encryptCipher = EncryptionUtilities.createAesCipher(key, Cipher.ENCRYPT_MODE);
        assertNotNull("Encrypt cipher should not be null", encryptCipher);
        assertEquals("Cipher algorithm must be AES/CBC/PKCS5Padding",
                "AES/CBC/PKCS5Padding", encryptCipher.getAlgorithm());

        byte[] encrypted = encryptCipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));
        assertNotNull("Encrypted data should not be null", encrypted);
        assertTrue("Encrypted data should have length > 0", encrypted.length > 0);

        // Act – create decrypt cipher and decrypt data
        Cipher decryptCipher = EncryptionUtilities.createAesCipher(key, Cipher.DECRYPT_MODE);
        assertNotNull("Decrypt cipher should not be null", decryptCipher);
        assertEquals("Cipher algorithm must be AES/CBC/PKCS5Padding",
                "AES/CBC/PKCS5Padding", decryptCipher.getAlgorithm());

        // Verify that both ciphers use the same IV (derived from the key)
        assertTrue("IVs must be identical for encrypt and decrypt ciphers",
                Arrays.equals(encryptCipher.getIV(), decryptCipher.getIV()));

        byte[] decrypted = decryptCipher.doFinal(encrypted);
        assertNotNull("Decrypted data should not be null", decrypted);

        // Assert – round‑trip yields original plaintext
        String result = new String(decrypted, StandardCharsets.UTF_8);
        assertEquals("Decrypted text must match original plaintext", plainText, result);
    }
}
