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

        // Assert – basic non‑null checks
        assertNotNull("Encryption cipher should not be null", encryptCipher);
        assertNotNull("Decryption cipher should not be null", decryptCipher);

        // The algorithm string may include mode and padding (e.g., "AES/CBC/PKCS5Padding").
        // We only need to verify that it is an AES‑based cipher.
        assertTrue("Encryption cipher algorithm should start with AES",
                encryptCipher.getAlgorithm().startsWith("AES"));
        assertTrue("Decryption cipher algorithm should start with AES",
                decryptCipher.getAlgorithm().startsWith("AES"));

        // Encrypt a known plaintext and then decrypt it, verifying round‑trip correctness
        byte[] plainText = "Hello, World!".getBytes(StandardCharsets.UTF_8);
        byte[] encrypted = encryptCipher.doFinal(plainText);
        byte[] decrypted = decryptCipher.doFinal(encrypted);

        assertArrayEquals("Decrypted bytes must match original plaintext", plainText, decrypted);
    }
}
