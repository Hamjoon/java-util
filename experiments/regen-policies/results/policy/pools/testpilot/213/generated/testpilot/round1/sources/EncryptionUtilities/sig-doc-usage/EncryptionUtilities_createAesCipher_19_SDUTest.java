package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.security.Key;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link EncryptionUtilities#createAesCipher(java.security.Key, int)}.
 */
public class EncryptionUtilities_createAesCipher_19_SDUTest {

    @Test
    public void testCreateAesCipher() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // 16‑byte key for AES‑128
        byte[] keyBytes = "0123456789ABCDEF".getBytes(StandardCharsets.UTF_8);
        Key key = new SecretKeySpec(keyBytes, "AES");

        // ----- Act -----------------------------------------------------------
        Cipher encryptCipher = EncryptionUtilities.createAesCipher(key, Cipher.ENCRYPT_MODE);
        Cipher decryptCipher = EncryptionUtilities.createAesCipher(key, Cipher.DECRYPT_MODE);

        // ----- Assert --------------------------------------------------------
        // Verify that the returned Cipher instances are correctly configured.
        assertNotNull(encryptCipher);
        assertNotNull(decryptCipher);
        assertEquals("AES/CBC/PKCS5Padding", encryptCipher.getAlgorithm());
        assertEquals("AES/CBC/PKCS5Padding", decryptCipher.getAlgorithm());

        // Simple round‑trip encryption/decryption to ensure the ciphers work together.
        String plainText = "The quick brown fox jumps over the lazy dog";
        byte[] plainBytes = plainText.getBytes(StandardCharsets.UTF_8);

        byte[] encrypted = encryptCipher.doFinal(plainBytes);
        assertNotNull(encrypted);
        assertThat(encrypted.length, greaterThan(0));

        byte[] decrypted = decryptCipher.doFinal(encrypted);
        assertNotNull(decrypted);
        String roundTrip = new String(decrypted, StandardCharsets.UTF_8);
        assertEquals(plainText, roundTrip);
    }
}
