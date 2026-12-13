package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;

import javax.crypto.Cipher;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

import static org.junit.Assert.*;

public class EncryptionUtilities_createAesCipher_18_SBDTest {

    @Test
    public void testCreateAesCipher() throws Exception {
        // Arrange
        String key = "mySecretKey123";
        String original = "The quick brown fox jumps over the lazy dog";

        // Act – create encrypt and decrypt ciphers using the same key
        Cipher encryptCipher = EncryptionUtilities.createAesCipher(key, Cipher.ENCRYPT_MODE);
        Cipher decryptCipher = EncryptionUtilities.createAesCipher(key, Cipher.DECRYPT_MODE);

        // Assert – basic properties of the cipher
        // The algorithm string may include mode and padding (e.g., "AES/CBC/PKCS5Padding").
        // We only need to verify that it is an AES cipher.
        assertTrue("Cipher algorithm should start with AES", encryptCipher.getAlgorithm().startsWith("AES"));
        assertNotNull(encryptCipher.getIV());
        assertNotNull(decryptCipher.getIV());

        // The IV is derived from the key, so both ciphers must have the same IV
        assertArrayEquals(encryptCipher.getIV(), decryptCipher.getIV());

        // Encrypt the plaintext
        byte[] encrypted = encryptCipher.doFinal(original.getBytes(StandardCharsets.UTF_8));
        assertNotNull(encrypted);
        assertTrue(encrypted.length > 0);
        // Ensure encryption actually changed the data
        assertFalse(Arrays.equals(original.getBytes(StandardCharsets.UTF_8), encrypted));

        // Decrypt the ciphertext
        byte[] decrypted = decryptCipher.doFinal(encrypted);
        assertNotNull(decrypted);
        String roundTrip = new String(decrypted, StandardCharsets.UTF_8);

        // The round‑trip must reproduce the original plaintext
        assertEquals(original, roundTrip);
    }
}
