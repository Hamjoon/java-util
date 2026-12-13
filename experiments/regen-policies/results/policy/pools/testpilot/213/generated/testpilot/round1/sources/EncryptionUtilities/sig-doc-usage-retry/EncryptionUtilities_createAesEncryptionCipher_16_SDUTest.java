package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;

import javax.crypto.Cipher;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class EncryptionUtilities_createAesEncryptionCipher_16_SDUTest {

    @Test
    public void testCreateAesEncryptionCipher() throws Exception {
        // Arrange
        String key = "testPassword";
        String plainText = "The quick brown fox jumps over the lazy dog";

        // Act – create the encryption cipher
        Cipher encryptCipher = EncryptionUtilities.createAesEncryptionCipher(key);

        // Assert – basic properties of the cipher
        assertNotNull("Cipher should not be null", encryptCipher);
        // The algorithm string includes mode and padding (e.g., "AES/CBC/PKCS5Padding")
        assertTrue("Cipher algorithm should start with AES", encryptCipher.getAlgorithm().startsWith("AES"));
        // The IV should be non‑null for CBC mode
        assertNotNull("IV should be generated for CBC mode", encryptCipher.getIV());

        // Encrypt some data
        byte[] encrypted = encryptCipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));
        assertNotNull("Encrypted data should not be null", encrypted);
        assertTrue("Encrypted data should have length > 0", encrypted.length > 0);

        // Decrypt using the matching decryption utility to verify the cipher works correctly
        Cipher decryptCipher = EncryptionUtilities.createAesDecryptionCipher(key);
        byte[] decrypted = decryptCipher.doFinal(encrypted);
        String roundTrip = new String(decrypted, StandardCharsets.UTF_8);

        // Verify that the round‑trip yields the original plaintext
        assertEquals("Decrypted text must match original plaintext", plainText, roundTrip);
    }
}
