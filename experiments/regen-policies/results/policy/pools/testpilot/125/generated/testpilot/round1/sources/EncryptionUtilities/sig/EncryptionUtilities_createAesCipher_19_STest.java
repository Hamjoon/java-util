package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.security.Key;

public class EncryptionUtilities_createAesCipher_19_STest {

    @Test
    public void testCreateAesCipher() throws Exception {
        // Prepare a deterministic 128‑bit AES key
        byte[] rawKey = new byte[16];
        for (int i = 0; i < rawKey.length; i++) {
            rawKey[i] = (byte) i;
        }
        Key key = new SecretKeySpec(rawKey, "AES");

        // Create an encrypting cipher and verify its configuration
        Cipher encryptCipher = EncryptionUtilities.createAesCipher(key, Cipher.ENCRYPT_MODE);
        assertNotNull("Cipher should not be null", encryptCipher);
        assertEquals("Cipher algorithm must be AES", "AES", encryptCipher.getAlgorithm());
        assertEquals("Cipher mode must be ENCRYPT_MODE", Cipher.ENCRYPT_MODE, encryptCipher.getMode());

        // Encrypt a known plaintext
        String plaintext = "The quick brown fox jumps over the lazy dog";
        byte[] encrypted = encryptCipher.doFinal(plaintext.getBytes("UTF-8"));
        assertNotNull("Encrypted data should not be null", encrypted);
        assertTrue("Encrypted data should have length > 0", encrypted.length > 0);

        // Create a decrypting cipher and verify its configuration
        Cipher decryptCipher = EncryptionUtilities.createAesCipher(key, Cipher.DECRYPT_MODE);
        assertNotNull("Cipher should not be null", decryptCipher);
        assertEquals("Cipher mode must be DECRYPT_MODE", Cipher.DECRYPT_MODE, decryptCipher.getMode());

        // Decrypt and verify round‑trip integrity
        byte[] decrypted = decryptCipher.doFinal(encrypted);
        String roundTrip = new String(decrypted, "UTF-8");
        assertEquals("Decrypted text must match original plaintext", plaintext, roundTrip);
    }
}
