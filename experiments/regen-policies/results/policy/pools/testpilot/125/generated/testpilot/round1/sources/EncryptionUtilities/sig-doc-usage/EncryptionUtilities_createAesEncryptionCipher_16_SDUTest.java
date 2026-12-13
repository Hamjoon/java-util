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
public class EncryptionUtilities_createAesEncryptionCipher_16_SDUTest {

    @Test
    public void testCreateAesEncryptionCipher() throws Exception {
        // Arrange
        String key = "testPassword123";
        String plainText = "The quick brown fox jumps over the lazy dog";

        // Act – create encryption and decryption ciphers
        Cipher encryptCipher = EncryptionUtilities.createAesEncryptionCipher(key);
        Cipher decryptCipher = EncryptionUtilities.createAesDecryptionCipher(key);

        // Assert – basic sanity checks
        assertNotNull("Encryption cipher should not be null", encryptCipher);
        assertNotNull("Decryption cipher should not be null", decryptCipher);
        assertThat("Cipher algorithm should be AES based", encryptCipher.getAlgorithm(),
                Matchers.containsString("AES"));
        assertThat("Cipher algorithm should be AES based", decryptCipher.getAlgorithm(),
                Matchers.containsString("AES"));

        // Act – encrypt then decrypt the data
        byte[] encrypted = encryptCipher.doFinal(plainText.getBytes("UTF-8"));
        assertNotNull("Encrypted data should not be null", encrypted);
        assertTrue("Encrypted data should have non‑zero length", encrypted.length > 0);

        byte[] decrypted = decryptCipher.doFinal(encrypted);
        assertNotNull("Decrypted data should not be null", decrypted);

        String roundTrip = new String(decrypted, "UTF-8");

        // Assert – round‑trip yields the original plaintext
        assertEquals("Decrypted text must match the original plaintext", plainText, roundTrip);
    }
}
