package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.security.Key;
import java.nio.charset.StandardCharsets;

public class EncryptionUtilities_createAesCipher_19_STest {

    @Test
    public void testCreateAesCipher() throws Exception {
        // Prepare a deterministic 128‑bit AES key
        byte[] keyBytes = new byte[16];
        for (int i = 0; i < keyBytes.length; i++) {
            keyBytes[i] = (byte) i;
        }
        Key key = new SecretKeySpec(keyBytes, "AES");

        // Sample plaintext
        String original = "The quick brown fox jumps over the lazy dog";
        byte[] plainBytes = original.getBytes(StandardCharsets.UTF_8);

        // Create an encrypting cipher via the utility method
        Cipher encryptCipher = EncryptionUtilities.createAesCipher(key, Cipher.ENCRYPT_MODE);
        assertEquals("AES", encryptCipher.getAlgorithm());

        // Encrypt the data
        byte[] encrypted = encryptCipher.doFinal(plainBytes);
        assertNotNull(encrypted);
        // Verify that some ciphertext was produced
        assertTrue(encrypted.length > 0);

        // Create a decrypting cipher via the same utility method
        Cipher decryptCipher = EncryptionUtilities.createAesCipher(key, Cipher.DECRYPT_MODE);
        assertEquals("AES", decryptCipher.getAlgorithm());

        // Decrypt and verify round‑trip integrity
        byte[] decrypted = decryptCipher.doFinal(encrypted);
        assertArrayEquals(plainBytes, decrypted);
    }
}
