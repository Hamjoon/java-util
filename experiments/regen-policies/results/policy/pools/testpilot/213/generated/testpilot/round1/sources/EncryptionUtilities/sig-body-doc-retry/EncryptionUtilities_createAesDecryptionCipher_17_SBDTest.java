package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import javax.crypto.Cipher;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link EncryptionUtilities#createAesDecryptionCipher(String)}.
 */
public class EncryptionUtilities_createAesDecryptionCipher_17_SBDTest {

    @Test
    public void testCreateAesDecryptionCipher() throws Exception {
        // Arrange: a deterministic key and a known plaintext
        String key = "mySecretKey12345";
        String plaintext = "The quick brown fox jumps over the lazy dog";

        // Act: create an encryption cipher and a decryption cipher using the same key
        Cipher encryptCipher = EncryptionUtilities.createAesEncryptionCipher(key);
        Cipher decryptCipher = EncryptionUtilities.createAesDecryptionCipher(key);

        // Assert: the decryption cipher reports the expected algorithm
        // EncryptionUtilities creates a cipher with AES/CBC/PKCS5Padding, so we assert that exact string.
        assertEquals("AES/CBC/PKCS5Padding", decryptCipher.getAlgorithm());

        // Encrypt the plaintext
        byte[] encrypted = encryptCipher.doFinal(plaintext.getBytes(StandardCharsets.UTF_8));

        // Decrypt the ciphertext
        byte[] decrypted = decryptCipher.doFinal(encrypted);
        String recovered = new String(decrypted, StandardCharsets.UTF_8);

        // Verify that decryption yields the original plaintext
        assertEquals(plaintext, recovered);
    }
}
