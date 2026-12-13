package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;

import javax.crypto.Cipher;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class EncryptionUtilities_createAesDecryptionCipher_17_SBDUTest {

    @Test
    public void testCreateAesDecryptionCipher() throws Exception {
        // Arrange
        String password = "testPassword123!";

        // Act
        Cipher encryptCipher = EncryptionUtilities.createAesEncryptionCipher(password);
        Cipher decryptCipher = EncryptionUtilities.createAesDecryptionCipher(password);

        // Assert – basic non‑null and algorithm checks
        assertNotNull("Encryption cipher should not be null", encryptCipher);
        assertNotNull("Decryption cipher should not be null", decryptCipher);
        assertEquals("Encryption cipher algorithm should be AES", "AES", encryptCipher.getAlgorithm());
        assertEquals("Decryption cipher algorithm should be AES", "AES", decryptCipher.getAlgorithm());

        // Encrypt a known plaintext and then decrypt it, verifying round‑trip correctness
        byte[] plainText = "Hello, World!".getBytes(StandardCharsets.UTF_8);
        byte[] encrypted = encryptCipher.doFinal(plainText);
        byte[] decrypted = decryptCipher.doFinal(encrypted);

        assertArrayEquals("Decrypted bytes must match original plaintext", plainText, decrypted);
    }
}
