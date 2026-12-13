package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;

public class EncryptionUtilities_createAesCipher_19_SBUTest {

    @Test
    public void testCreateAesCipher() throws Exception {
        // Prepare a deterministic 16‑byte key (must be exactly 16 bytes for AES‑128)
        // "testkey" = 7 chars, "123456789" = 9 chars → total 16 chars = 16 bytes in UTF‑8
        byte[] keyBytes = "testkey123456789".getBytes(StandardCharsets.UTF_8);
        SecretKeySpec key = new SecretKeySpec(keyBytes, "AES");

        // Expected IV is MD5(keyBytes)
        MessageDigest md5 = MessageDigest.getInstance("MD5");
        md5.update(keyBytes);
        byte[] expectedIv = md5.digest();

        // Create encryption cipher
        Cipher encryptCipher = EncryptionUtilities.createAesCipher(key, Cipher.ENCRYPT_MODE);

        // Verify algorithm name
        assertEquals("AES/CBC/PKCS5Padding", encryptCipher.getAlgorithm());

        // Verify IV matches the MD5‑derived value
        assertArrayEquals(expectedIv, encryptCipher.getIV());

        // Encrypt a sample plaintext
        byte[] plain = "Hello World".getBytes(StandardCharsets.UTF_8);
        byte[] cipherText = encryptCipher.doFinal(plain);
        assertNotNull(cipherText);
        assertTrue(cipherText.length > 0);

        // Create decryption cipher
        Cipher decryptCipher = EncryptionUtilities.createAesCipher(key, Cipher.DECRYPT_MODE);
        // Verify decryption IV is the same (Cipher#getIV returns the IV used for decryption)
        assertArrayEquals(expectedIv, decryptCipher.getIV());

        // Decrypt and verify round‑trip
        byte[] recovered = decryptCipher.doFinal(cipherText);
        assertArrayEquals(plain, recovered);
    }
}
