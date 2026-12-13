package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

public class EncryptionUtilities_createAesEncryptionCipher_16_SDTest {

    @Test
    public void testCreateAesEncryptionCipher() throws Exception {
        // A 16‑byte key for AES‑128 (the method under test expects a String key)
        String key = "0123456789abcdef";

        // Invoke the method under test
        Cipher encryptCipher = EncryptionUtilities.createAesEncryptionCipher(key);
        assertNotNull("Cipher should not be null", encryptCipher);
        assertEquals("Cipher algorithm must be AES", "AES", encryptCipher.getAlgorithm());

        // Prepare a matching decryption cipher (using the same key) to verify round‑trip
        SecretKeySpec secretKey = new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "AES");
        Cipher decryptCipher = Cipher.getInstance("AES");
        decryptCipher.init(Cipher.DECRYPT_MODE, secretKey);

        // Sample plaintext
        byte[] plain = "HelloWorld".getBytes(StandardCharsets.UTF_8);

        // Encrypt with the cipher returned by the utility
        byte[] encrypted = encryptCipher.doFinal(plain);
        assertNotNull("Encrypted data should not be null", encrypted);
        assertTrue("Encrypted data should have non‑zero length", encrypted.length > 0);

        // Decrypt with the manually created decryption cipher
        byte[] decrypted = decryptCipher.doFinal(encrypted);
        assertArrayEquals("Decrypted data must match original plaintext", plain, decrypted);
    }
}
