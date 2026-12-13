package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import javax.crypto.Cipher;
import java.nio.charset.StandardCharsets;

public class EncryptionUtilities_createAesEncryptionCipher_16_SBUTest {

    @Test
    public void testCreateAesEncryptionCipher() throws Exception {
        // Arrange
        String key = "testPassword";

        // Act – create the encryption cipher
        Cipher encryptCipher = EncryptionUtilities.createAesEncryptionCipher(key);

        // Assert – basic properties of the cipher
        assertNotNull("Encryption cipher should not be null", encryptCipher);
        assertEquals("Cipher should be in ENCRYPT_MODE", Cipher.ENCRYPT_MODE, encryptCipher.getMode());
        assertEquals("Cipher algorithm should be AES/CBC/PKCS5Padding",
                "AES/CBC/PKCS5Padding", encryptCipher.getAlgorithm());

        // Encrypt a known plaintext
        byte[] plaintext = "Hello World!".getBytes(StandardCharsets.UTF_8);
        byte[] encrypted = encryptCipher.doFinal(plaintext);
        assertNotNull("Encrypted data should not be null", encrypted);
        assertThat("Encrypted data should have positive length", encrypted.length, Matchers.greaterThan(0));

        // Create the corresponding decryption cipher
        Cipher decryptCipher = EncryptionUtilities.createAesDecryptionCipher(key);
        assertNotNull("Decryption cipher should not be null", decryptCipher);
        assertEquals("Cipher should be in DECRYPT_MODE", Cipher.DECRYPT_MODE, decryptCipher.getMode());

        // Decrypt and verify we get the original plaintext back
        byte[] decrypted = decryptCipher.doFinal(encrypted);
        assertArrayEquals("Decrypted data should match original plaintext", plaintext, decrypted);
    }
}
