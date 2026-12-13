package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.security.Key;

import static org.junit.Assert.*;

public class EncryptionUtilities_createAesCipher_19_SDTest {

    @Test
    public void testCreateAesCipher() throws Exception {
        // Prepare a 16‑byte AES key (128‑bit)
        byte[] keyBytes = new byte[] {
                0x00, 0x01, 0x02, 0x03,
                0x04, 0x05, 0x06, 0x07,
                0x08, 0x09, 0x0A, 0x0B,
                0x0C, 0x0D, 0x0E, 0x0F
        };
        Key key = new SecretKeySpec(keyBytes, "AES");

        // Create an encrypt‑mode cipher
        Cipher encryptCipher = EncryptionUtilities.createAesCipher(key, Cipher.ENCRYPT_MODE);
        assertNotNull("Encrypt cipher should not be null", encryptCipher);
        assertEquals("Cipher algorithm must be AES/CBC/PKCS5Padding",
                "AES/CBC/PKCS5Padding", encryptCipher.getAlgorithm());

        // Encrypt a sample plaintext
        byte[] plain = "JUnit test payload".getBytes("UTF-8");
        byte[] encrypted = encryptCipher.doFinal(plain);
        assertNotNull("Encrypted data must not be null", encrypted);
        assertFalse("Encrypted data must differ from plaintext", java.util.Arrays.equals(plain, encrypted));

        // Create a decrypt‑mode cipher with the same key
        Cipher decryptCipher = EncryptionUtilities.createAesCipher(key, Cipher.DECRYPT_MODE);
        assertNotNull("Decrypt cipher should not be null", decryptCipher);
        assertEquals("Cipher algorithm must be AES/CBC/PKCS5Padding",
                "AES/CBC/PKCS5Padding", decryptCipher.getAlgorithm());

        // Decrypt and verify we get the original plaintext back
        byte[] decrypted = decryptCipher.doFinal(encrypted);
        assertArrayEquals("Decrypted data must match original plaintext", plain, decrypted);
    }
}
