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
        byte[] rawKey = new byte[16];
        for (int i = 0; i < rawKey.length; i++) {
            rawKey[i] = (byte) i;
        }
        Key key = new SecretKeySpec(rawKey, "AES");

        // Create an encrypting cipher and verify its basic configuration
        Cipher encryptCipher = EncryptionUtilities.createAesCipher(key, Cipher.ENCRYPT_MODE);
        assertNotNull("Cipher should not be null", encryptCipher);
        assertEquals("Cipher algorithm must be AES", "AES", encryptCipher.getAlgorithm());

        // Encrypt a known plaintext
        String plaintext = "The quick brown fox jumps over the lazy dog";
        byte[] encrypted = encryptCipher.doFinal(plaintext.getBytes(StandardCharsets.UTF_8));
        assertNotNull("Encrypted data should not be null", encrypted);
        assertTrue("Encrypted data should have length > 0", encrypted.length > 0);

        // Create a decrypting cipher and verify its basic configuration
        Cipher decryptCipher = EncryptionUtilities.createAesCipher(key, Cipher.DECRYPT_MODE);
        assertNotNull("Cipher should not be null", decryptCipher);
        assertEquals("Cipher algorithm must be AES", "AES", decryptCipher.getAlgorithm());

        // Decrypt and verify round‑trip integrity
        byte[] decrypted = decryptCipher.doFinal(encrypted);
        String roundTrip = new String(decrypted, StandardCharsets.UTF_8);
        assertEquals("Decrypted text must match original plaintext", plaintext, roundTrip);
    }
}
