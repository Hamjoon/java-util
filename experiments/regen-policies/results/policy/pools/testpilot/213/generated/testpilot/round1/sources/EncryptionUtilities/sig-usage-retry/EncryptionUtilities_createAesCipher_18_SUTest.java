package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import javax.crypto.Cipher;
import javax.crypto.BadPaddingException;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link EncryptionUtilities#createAesCipher(String, int)}.
 */
public class EncryptionUtilities_createAesCipher_18_SUTest {

    @Test
    public void testCreateAesCipher() throws Exception {
        // Arrange
        String password = "testPassword123";
        String plainText = "The quick brown fox jumps over the lazy dog";

        // Act – create an encrypt‑mode cipher and encrypt the data
        Cipher encryptCipher = EncryptionUtilities.createAesCipher(password, Cipher.ENCRYPT_MODE);
        assertNotNull("Encrypt cipher should not be null", encryptCipher);
        // The concrete implementation uses AES/CBC/PKCS5Padding, so we only assert that it starts with "AES"
        assertThat("Cipher algorithm should start with AES", encryptCipher.getAlgorithm(),
                Matchers.startsWith("AES"));

        byte[] encrypted = encryptCipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));
        assertNotNull("Encrypted data should not be null", encrypted);
        assertThat("Encrypted data should have positive length", encrypted.length,
                Matchers.greaterThan(0));

        // Act – create a decrypt‑mode cipher with the same password and decrypt the data
        Cipher decryptCipher = EncryptionUtilities.createAesCipher(password, Cipher.DECRYPT_MODE);
        assertNotNull("Decrypt cipher should not be null", decryptCipher);
        assertThat("Cipher algorithm should start with AES", decryptCipher.getAlgorithm(),
                Matchers.startsWith("AES"));

        byte[] decrypted = decryptCipher.doFinal(encrypted);
        String decryptedText = new String(decrypted, StandardCharsets.UTF_8);

        // Assert – the decrypted text matches the original plain text
        assertEquals("Decrypted text must equal the original plain text", plainText, decryptedText);

        // Additional sanity check – decryption with a wrong password must fail
        Cipher wrongDecryptCipher = EncryptionUtilities.createAesCipher("wrongPassword", Cipher.DECRYPT_MODE);
        try {
            wrongDecryptCipher.doFinal(encrypted);
            fail("Decryption with an incorrect password should throw BadPaddingException");
        } catch (BadPaddingException expected) {
            // Expected outcome
        }
    }
}
