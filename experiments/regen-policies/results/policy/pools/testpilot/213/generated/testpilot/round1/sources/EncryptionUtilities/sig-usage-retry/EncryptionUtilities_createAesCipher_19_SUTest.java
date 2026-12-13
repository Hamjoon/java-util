package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Arrays;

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
        // The implementation uses AES/CBC/PKCS5Padding, so accept that exact algorithm string
        assertEquals("Cipher algorithm should be AES/CBC/PKCS5Padding",
                "AES/CBC/PKCS5Padding", encryptCipher.getAlgorithm());

        // Capture the IV that was generated for the encryption cipher
        byte[] iv = encryptCipher.getIV();
        assertNotNull("IV should not be null after cipher initialization", iv);
        assertEquals("IV length for AES should be 16 bytes", 16, iv.length);

        // Encrypt a sample plaintext
        byte[] plaintext = "JUnitTestPlaintext".getBytes(StandardCharsets.UTF_8);
        byte[] ciphertext = encryptCipher.doFinal(plaintext);
        assertNotNull("Ciphertext should not be null", ciphertext);
        assertFalse("Ciphertext should differ from plaintext",
                Arrays.equals(plaintext, ciphertext));

        // Create a decryption cipher using the same key and the captured IV
        Cipher decryptCipher = EncryptionUtilities.createAesCipher(key, Cipher.DECRYPT_MODE);
        // Re‑initialize it with the correct IV so that decryption succeeds
        decryptCipher.init(Cipher.DECRYPT_MODE, key, new IvParameterSpec(iv));

        // Verify round‑trip
        byte[] recovered = decryptCipher.doFinal(ciphertext);
        assertArrayEquals("Decrypted data must match original plaintext", plaintext, recovered);
    }
}
