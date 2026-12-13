package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import javax.crypto.Cipher;
import java.nio.charset.StandardCharsets;

public class EncryptionUtilities_createAesCipher_18_SUTest {

    @Test
    public void testCreateAesCipher() throws Exception {
        // Arrange
        String password = "mySecretPassword";
        byte[] plainText = "Hello World!".getBytes(StandardCharsets.UTF_8);

        // Act: create encryption and decryption ciphers using the same password
        Cipher encryptCipher = EncryptionUtilities.createAesCipher(password, Cipher.ENCRYPT_MODE);
        Cipher decryptCipher = EncryptionUtilities.createAesCipher(password, Cipher.DECRYPT_MODE);

        // Assert basic properties
        assertNotNull("Encryption cipher should not be null", encryptCipher);
        assertNotNull("Decryption cipher should not be null", decryptCipher);
        // The actual algorithm string includes mode and padding (e.g., "AES/CBC/PKCS5Padding").
        // We only need to verify that it is an AES cipher.
        assertTrue("Cipher algorithm should start with AES", encryptCipher.getAlgorithm().startsWith("AES"));

        // Encrypt the plaintext
        byte[] encrypted = encryptCipher.doFinal(plainText);
        assertNotNull("Encrypted data should not be null", encrypted);
        assertFalse("Encrypted data should differ from plaintext",
                java.util.Arrays.equals(plainText, encrypted));

        // Decrypt the ciphertext
        byte[] decrypted = decryptCipher.doFinal(encrypted);
        assertNotNull("Decrypted data should not be null", decrypted);
        assertArrayEquals("Decrypted data should match original plaintext", plainText, decrypted);
    }
}
