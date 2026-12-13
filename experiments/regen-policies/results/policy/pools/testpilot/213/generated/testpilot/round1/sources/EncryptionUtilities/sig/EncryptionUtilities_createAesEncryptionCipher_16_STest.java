package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import javax.crypto.Cipher;

/**
 * Tests for {@link EncryptionUtilities#createAesEncryptionCipher(String)}.
 */
public class EncryptionUtilities_createAesEncryptionCipher_16_STest {

    @Test
    public void testCreateAesEncryptionCipher() throws Exception {
        // Arrange
        String key = "mySecretKey12345";

        // Act
        Cipher cipher = EncryptionUtilities.createAesEncryptionCipher(key);

        // Assert basic contract
        assertNotNull("Cipher should not be null", cipher);
        assertEquals("Cipher algorithm should be AES", "AES", cipher.getAlgorithm());
        assertEquals("Cipher must be initialized for encryption",
                     Cipher.ENCRYPT_MODE, cipher.getMode());

        // Functional sanity check – encrypt a short payload
        String plainText = "HelloWorld";
        byte[] encrypted = cipher.doFinal(plainText.getBytes("UTF-8"));
        assertNotNull("Encrypted data must not be null", encrypted);
        assertTrue("Encrypted data must have positive length", encrypted.length > 0);

        // If a matching decryption helper exists, verify round‑trip.
        // This uses reflection so the test still compiles even if the method is absent.
        try {
            java.lang.reflect.Method decMethod =
                    EncryptionUtilities.class.getMethod("createAesDecryptionCipher", String.class);
            Cipher decCipher = (Cipher) decMethod.invoke(null, key);
            assertNotNull("Decryption cipher should not be null", decCipher);
            assertEquals("Decryption cipher algorithm should be AES", "AES", decCipher.getAlgorithm());
            assertEquals("Decryption cipher must be initialized for decryption",
                         Cipher.DECRYPT_MODE, decCipher.getMode());

            byte[] decrypted = decCipher.doFinal(encrypted);
            assertEquals("Decrypted text must equal original plaintext",
                         plainText, new String(decrypted, "UTF-8"));
        } catch (NoSuchMethodException ignored) {
            // No decryption helper – the test is satisfied with the encryption checks above.
        }
    }
}
