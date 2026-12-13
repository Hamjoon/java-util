package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link EncryptionUtilities#createAesEncryptionCipher(String)}.
 */
public class EncryptionUtilities_createAesEncryptionCipher_16_STest {

    @Test
    public void testCreateAesEncryptionCipher() throws Exception {
        // A 16‑character key gives a 128‑bit AES key (AES requires 16, 24 or 32 bytes)
        String key = "mySecretKey12345";

        // Invoke the method under test
        Cipher encryptCipher = EncryptionUtilities.createAesEncryptionCipher(key);

        // Basic sanity checks on the returned Cipher
        assertNotNull("Cipher should not be null", encryptCipher);
        assertEquals("Cipher algorithm should be AES", "AES", encryptCipher.getAlgorithm());
        assertEquals("Cipher should be initialized for encryption",
                     Cipher.ENCRYPT_MODE, encryptCipher.getMode());

        // Encrypt a known plaintext
        byte[] plain = "HelloWorld".getBytes(StandardCharsets.UTF_8);
        byte[] encrypted = encryptCipher.doFinal(plain);

        assertNotNull("Encrypted data should not be null", encrypted);
        assertThat("Encrypted data should have positive length",
                   encrypted.length, Matchers.greaterThan(0));

        // Build a decryption Cipher using the same key (mirroring what the utility likely does)
        SecretKeySpec secretKey = new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "AES");
        Cipher decryptCipher = Cipher.getInstance("AES");
        decryptCipher.init(Cipher.DECRYPT_MODE, secretKey);

        // Decrypt and verify we get the original plaintext back
        byte[] decrypted = decryptCipher.doFinal(encrypted);
        assertArrayEquals("Decrypted data must match original plaintext", plain, decrypted);
    }
}
