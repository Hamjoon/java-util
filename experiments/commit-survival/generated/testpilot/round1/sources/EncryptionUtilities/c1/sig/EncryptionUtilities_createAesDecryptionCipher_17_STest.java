package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import javax.crypto.Cipher;
import java.nio.charset.StandardCharsets;

public class EncryptionUtilities_createAesDecryptionCipher_17_STest {

    @Test
    public void testCreateAesDecryptionCipher() throws Exception {
        // A 16‑character key gives a 128‑bit AES key (most common default)
        String key = "0123456789abcdef";

        // Create matching encryption and decryption ciphers
        Cipher encryptCipher = EncryptionUtilities.createAesEncryptionCipher(key);
        Cipher decryptCipher = EncryptionUtilities.createAesDecryptionCipher(key);

        // Both ciphers should be configured for AES
        assertThat(encryptCipher.getAlgorithm(), Matchers.containsString("AES"));
        assertThat(decryptCipher.getAlgorithm(), Matchers.containsString("AES"));

        // Sample data to encrypt/decrypt
        byte[] plain = "The quick brown fox".getBytes(StandardCharsets.UTF_8);

        // Encrypt with the encryption cipher
        byte[] encrypted = encryptCipher.doFinal(plain);

        // Decrypt with the decryption cipher
        byte[] decrypted = decryptCipher.doFinal(encrypted);

        // Verify that decryption restores the original plaintext
        assertArrayEquals(plain, decrypted);
    }
}
