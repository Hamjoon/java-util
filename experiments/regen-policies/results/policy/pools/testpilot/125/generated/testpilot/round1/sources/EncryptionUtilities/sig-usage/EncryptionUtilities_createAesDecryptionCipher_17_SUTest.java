package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;

import javax.crypto.Cipher;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertTrue;

public class EncryptionUtilities_createAesDecryptionCipher_17_SUTest {

    @Test
    public void testCreateAesDecryptionCipher() throws Exception {
        // Arrange
        String password = "mySecretPassword";
        byte[] plainText = "Hello World!".getBytes(StandardCharsets.UTF_8);

        // Act – create encryption cipher, encrypt the data
        Cipher encryptCipher = EncryptionUtilities.createAesEncryptionCipher(password);
        byte[] encrypted = encryptCipher.doFinal(plainText);

        // Act – create decryption cipher, decrypt the data
        Cipher decryptCipher = EncryptionUtilities.createAesDecryptionCipher(password);
        byte[] decrypted = decryptCipher.doFinal(encrypted);

        // Assert – the decrypted bytes match the original plaintext
        assertArrayEquals("Decrypted data should equal original plaintext", plainText, decrypted);

        // Additional sanity check: the cipher algorithm should be AES‑based
        assertTrue("Decryption cipher should be AES based",
                decryptCipher.getAlgorithm().toUpperCase().contains("AES"));
    }
}
