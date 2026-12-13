package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.Key;

import static org.junit.Assert.*;

public class EncryptionUtilities_createAesCipher_19_SUTest {

    @Test
    public void testCreateAesCipher() throws Exception {
        // Prepare a 128‑bit AES key (16 bytes)
        byte[] keyBytes = new byte[16];
        for (int i = 0; i < keyBytes.length; i++) {
            keyBytes[i] = (byte) i; // deterministic content
        }
        Key key = new SecretKeySpec(keyBytes, "AES");

        // Create encryption cipher via the method under test
        Cipher encryptCipher = EncryptionUtilities.createAesCipher(key, Cipher.ENCRYPT_MODE);
        assertNotNull("Encryption cipher should not be null", encryptCipher);
        assertEquals("Cipher algorithm should be AES", "AES", encryptCipher.getAlgorithm());

        // Encrypt a sample plaintext
        byte[] plaintext = "JUnitTestPlaintext".getBytes(StandardCharsets.UTF_8);
        byte[] ciphertext = encryptCipher.doFinal(plaintext);
        assertNotNull("Ciphertext should not be null", ciphertext);
        assertFalse("Ciphertext should differ from plaintext", java.util.Arrays.equals(plaintext, ciphertext));

        // Create decryption cipher and verify round‑trip
        Cipher decryptCipher = EncryptionUtilities.createAesCipher(key, Cipher.DECRYPT_MODE);
        assertNotNull("Decryption cipher should not be null", decryptCipher);
        byte[] recovered = decryptCipher.doFinal(ciphertext);
        assertArrayEquals("Decrypted data must match original plaintext", plaintext, recovered);
    }
}
