package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import javax.crypto.Cipher;

/**
 * Tests for {@link EncryptionUtilities#createAesEncryptionCipher(String)}.
 */
public class EncryptionUtilities_createAesEncryptionCipher_16_SBTest {

    @Test
    public void testCreateAesEncryptionCipher() throws Exception {
        // A 16‑character key gives a 128‑bit AES key (the implementation pads/truncates as needed)
        String key = "0123456789ABCDEF";

        // Create the encryption cipher and verify basic properties
        Cipher encryptCipher = EncryptionUtilities.createAesEncryptionCipher(key);
        assertNotNull("Encryption cipher should not be null", encryptCipher);
        // The implementation returns a full transformation string (e.g., "AES/CBC/PKCS5Padding")
        assertThat("Cipher algorithm should start with AES", encryptCipher.getAlgorithm(),
                Matchers.startsWith("AES"));

        // Encrypt a known plaintext
        byte[] plainText = "Hello World!".getBytes("UTF-8");
        byte[] encrypted = encryptCipher.doFinal(plainText);
        assertNotNull("Encrypted data should not be null", encrypted);
        assertThat("Encrypted data should have a positive length", encrypted.length,
                Matchers.greaterThan(0));

        // Decrypt using the complementary decryption method (assumed to exist)
        Cipher decryptCipher = EncryptionUtilities.createAesDecryptionCipher(key);
        assertNotNull("Decryption cipher should not be null", decryptCipher);
        assertThat("Cipher algorithm should start with AES", decryptCipher.getAlgorithm(),
                Matchers.startsWith("AES"));

        // Decrypt and verify we get the original plaintext back
        byte[] decrypted = decryptCipher.doFinal(encrypted);
        assertArrayEquals("Decrypted data should match the original plaintext", plainText, decrypted);
    }
}
