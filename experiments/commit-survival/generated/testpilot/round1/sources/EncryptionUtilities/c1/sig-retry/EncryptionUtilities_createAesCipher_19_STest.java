package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.Key;

public class EncryptionUtilities_createAesCipher_19_STest {

    @Test
    public void testCreateAesCipher() throws Exception {
        // Prepare a 128‑bit AES key (16 bytes)
        byte[] keyBytes = new byte[16];
        for (int i = 0; i < keyBytes.length; i++) {
            keyBytes[i] = (byte) i; // deterministic content
        }
        Key aesKey = new SecretKeySpec(keyBytes, "AES");

        // Create cipher for encryption
        Cipher encryptCipher = EncryptionUtilities.createAesCipher(aesKey, Cipher.ENCRYPT_MODE);
        assertNotNull("Cipher should not be null", encryptCipher);
        // The implementation uses AES/CBC/PKCS5Padding, so we only assert that it starts with "AES"
        assertTrue("Cipher algorithm must start with AES", encryptCipher.getAlgorithm().startsWith("AES"));

        // Encrypt a sample plaintext
        String plainText = "JUnitTestMessage";
        byte[] plainBytes = plainText.getBytes(StandardCharsets.UTF_8);
        byte[] encrypted = encryptCipher.doFinal(plainBytes);
        assertNotNull("Encrypted data should not be null", encrypted);
        assertThat("Encrypted data should have positive length", encrypted.length, Matchers.greaterThan(0));

        // Create cipher for decryption using the same key
        Cipher decryptCipher = EncryptionUtilities.createAesCipher(aesKey, Cipher.DECRYPT_MODE);
        assertNotNull("Decrypt cipher should not be null", decryptCipher);
        assertTrue("Decrypt cipher algorithm must start with AES", decryptCipher.getAlgorithm().startsWith("AES"));

        // Decrypt and verify we get the original plaintext back
        byte[] decrypted = decryptCipher.doFinal(encrypted);
        assertNotNull("Decrypted data should not be null", decrypted);
        String recovered = new String(decrypted, StandardCharsets.UTF_8);
        assertEquals("Decrypted text must match original", plainText, recovered);
    }
}
