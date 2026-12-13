package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class EncryptionUtilities_createAesEncryptionCipher_16_SDTest {

    @Test
    public void testCreateAesEncryptionCipher() throws Exception {
        // A 16‑byte key for AES‑128 (the method under test expects a String key)
        String key = "0123456789abcdef";

        // Invoke the method under test
        Cipher encryptCipher = EncryptionUtilities.createAesEncryptionCipher(key);
        assertNotNull("Cipher should not be null", encryptCipher);
        // The utility creates a cipher with CBC mode and PKCS5 padding
        assertEquals("Cipher algorithm must be AES/CBC/PKCS5Padding",
                "AES/CBC/PKCS5Padding", encryptCipher.getAlgorithm());

        // Retrieve the IV that the utility generated for the encryption cipher
        byte[] iv = encryptCipher.getIV();
        assertNotNull("IV should not be null", iv);
        assertEquals("IV length for AES should be 16 bytes", 16, iv.length);

        // Prepare a matching decryption cipher (using the same key and IV) to verify round‑trip
        SecretKeySpec secretKey = new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "AES");
        Cipher decryptCipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        decryptCipher.init(Cipher.DECRYPT_MODE, secretKey, new IvParameterSpec(iv));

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
