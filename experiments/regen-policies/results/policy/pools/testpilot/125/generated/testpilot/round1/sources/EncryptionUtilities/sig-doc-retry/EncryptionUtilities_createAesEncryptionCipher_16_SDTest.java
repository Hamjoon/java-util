package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;

import javax.crypto.Cipher;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Arrays;

import static org.junit.Assert.*;

public class EncryptionUtilities_createAesEncryptionCipher_16_SDTest {

    @Test
    public void testCreateAesEncryptionCipher() throws Exception {
        // Arrange – a deterministic key (the implementation pads/truncates as needed)
        String key = "MySuperSecretKey";

        // Act – create the AES encryption cipher
        Cipher cipher = EncryptionUtilities.createAesEncryptionCipher(key);

        // Assert – the cipher is non‑null and configured for AES
        assertNotNull("Cipher should not be null", cipher);
        // The implementation uses AES with CBC mode and PKCS5 padding.
        // Accept any algorithm string that starts with "AES"
        assertTrue("Cipher algorithm should start with AES", cipher.getAlgorithm().startsWith("AES"));

        // The cipher must be initialized for encryption; attempting to encrypt should succeed
        String plainText = "The quick brown fox jumps over the lazy dog";
        byte[] encrypted = cipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));

        // The encrypted payload must be non‑empty and different from the plaintext
        assertNotNull("Encrypted data should not be null", encrypted);
        assertTrue("Encrypted data should have length > 0", encrypted.length > 0);
        assertFalse("Encrypted data should differ from plaintext bytes",
                Arrays.equals(plainText.getBytes(StandardCharsets.UTF_8), encrypted));

        // For extra confidence, encode/decode with Base64 to ensure the bytes are usable
        String base64 = Base64.getEncoder().encodeToString(encrypted);
        assertNotNull("Base64 representation should not be null", base64);
        assertFalse("Base64 string should not be empty", base64.isEmpty());
    }
}
