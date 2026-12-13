package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.security.MessageDigest;
import java.util.Arrays;

public class EncryptionUtilities_createAesCipher_19_SBTest {

    @Test
    public void testCreateAesCipher() throws Exception {
        // Prepare a deterministic 16‑byte AES key
        byte[] keyBytes = new byte[16];
        for (int i = 0; i < keyBytes.length; i++) {
            keyBytes[i] = (byte) i;               // 0,1,2,…,15
        }
        SecretKeySpec key = new SecretKeySpec(keyBytes, "AES");

        // Compute the expected IV (MD5 of the key bytes)
        MessageDigest md = MessageDigest.getInstance("MD5");
        md.update(keyBytes);
        byte[] expectedIv = md.digest();

        // Create the cipher in ENCRYPT mode
        Cipher encryptCipher = EncryptionUtilities.createAesCipher(key, Cipher.ENCRYPT_MODE);

        // Verify algorithm name
        assertEquals("AES/CBC/PKCS5Padding", encryptCipher.getAlgorithm());

        // Verify that the IV used by the cipher matches the MD5‑derived IV
        assertArrayEquals(expectedIv, encryptCipher.getIV());

        // Simple round‑trip test: encrypt then decrypt and compare with original plaintext
        String plainText = "The quick brown fox jumps over the lazy dog";
        byte[] plainBytes = plainText.getBytes("UTF-8");

        byte[] encrypted = encryptCipher.doFinal(plainBytes);

        // Create a decrypt cipher using the same key
        Cipher decryptCipher = EncryptionUtilities.createAesCipher(key, Cipher.DECRYPT_MODE);
        // The decrypt cipher must use the same IV; the method recomputes it from the key,
        // so we can rely on that rather than setting it manually.
        byte[] decrypted = decryptCipher.doFinal(encrypted);

        // Verify that decryption yields the original plaintext
        assertArrayEquals(plainBytes, decrypted);
    }
}
