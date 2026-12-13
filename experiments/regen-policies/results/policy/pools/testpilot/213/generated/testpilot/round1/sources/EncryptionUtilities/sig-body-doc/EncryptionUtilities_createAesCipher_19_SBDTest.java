package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.security.MessageDigest;
import java.util.Arrays;

import static org.junit.Assert.*;

public class EncryptionUtilities_createAesCipher_19_SBDTest {

    @Test
    public void testCreateAesCipher() throws Exception {
        // ----- Arrange -----
        // A deterministic 16‑byte key (AES requires 16/24/32 bytes)
        byte[] keyBytes = "0123456789abcdef".getBytes(StandardCharsets.UTF_8);
        Key key = new SecretKeySpec(keyBytes, "AES");

        // Expected IV is the MD5 digest of the key bytes (as implemented in the utility)
        MessageDigest md = MessageDigest.getInstance("MD5");
        md.update(keyBytes);
        byte[] expectedIv = md.digest();

        // Sample plaintext for a round‑trip test
        byte[] plain = "The quick brown fox jumps over the lazy dog".getBytes(StandardCharsets.UTF_8);

        // ----- Act -----
        // Create an encrypting cipher using the utility method
        Cipher encryptCipher = EncryptionUtilities.createAesCipher(key, Cipher.ENCRYPT_MODE);
        // Encrypt the plaintext
        byte[] encrypted = encryptCipher.doFinal(plain);

        // Create a decrypting cipher using the same utility method
        Cipher decryptCipher = EncryptionUtilities.createAesCipher(key, Cipher.DECRYPT_MODE);
        // Decrypt the ciphertext
        byte[] decrypted = decryptCipher.doFinal(encrypted);

        // ----- Assert -----
        // 1. Cipher algorithm must be AES/CBC/PKCS5Padding
        assertEquals("AES/CBC/PKCS5Padding", encryptCipher.getAlgorithm());

        // 2. The IV used by the cipher must match the MD5‑derived IV
        assertTrue("IV does not match expected MD5‑derived value",
                Arrays.equals(expectedIv, encryptCipher.getIV()));
        assertTrue("IV does not match expected MD5‑derived value (decrypt cipher)",
                Arrays.equals(expectedIv, decryptCipher.getIV()));

        // 3. Decrypted data must equal the original plaintext (round‑trip validation)
        assertArrayEquals("Decrypted bytes differ from original plaintext", plain, decrypted);
    }
}
