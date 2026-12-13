package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;

import javax.crypto.Cipher;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class EncryptionUtilities_createAesCipher_18_STest {

    @Test
    public void testCreateAesCipher() throws Exception {
        // A valid 16‑byte AES key (128‑bit)
        String key = "0123456789abcdef";

        // -----------------------------------------------------------------
        // 1. Verify that a cipher can be created for ENCRYPT_MODE and is
        //    correctly initialised for AES.
        // -----------------------------------------------------------------
        Cipher encryptCipher = EncryptionUtilities.createAesCipher(key, Cipher.ENCRYPT_MODE);
        assertNotNull("Cipher should not be null", encryptCipher);
        assertEquals("Cipher algorithm must be AES", "AES", encryptCipher.getAlgorithm());

        // -----------------------------------------------------------------
        // 2. Encrypt a known plaintext and ensure the ciphertext differs.
        // -----------------------------------------------------------------
        byte[] plain = "HelloWorld".getBytes(StandardCharsets.UTF_8);
        byte[] cipherText = encryptCipher.doFinal(plain);
        assertNotNull("Ciphertext must not be null", cipherText);
        assertFalse("Ciphertext should differ from plaintext", java.util.Arrays.equals(plain, cipherText));

        // -----------------------------------------------------------------
        // 3. Decrypt the ciphertext with a cipher created for DECRYPT_MODE
        //    and verify the original plaintext is recovered.
        // -----------------------------------------------------------------
        Cipher decryptCipher = EncryptionUtilities.createAesCipher(key, Cipher.DECRYPT_MODE);
        assertNotNull("Decrypt cipher should not be null", decryptCipher);
        byte[] recovered = decryptCipher.doFinal(cipherText);
        assertArrayEquals("Decrypted data must match original plaintext", plain, recovered);

        // -----------------------------------------------------------------
        // 4. Verify that an invalid key length results in an exception.
        // -----------------------------------------------------------------
        String shortKey = "short";
        try {
            EncryptionUtilities.createAesCipher(shortKey, Cipher.ENCRYPT_MODE);
            fail("Expected an exception due to invalid key length");
        } catch (Exception e) {
            // The exact exception type may vary (InvalidKeyException, IllegalArgumentException, etc.)
            // We only assert that an exception was thrown.
            assertTrue("Exception should indicate a key problem",
                    e.getMessage().toLowerCase().contains("key"));
        }
    }
}
