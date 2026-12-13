package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.security.Key;
import java.nio.charset.StandardCharsets;

public class EncryptionUtilities_createAesCipher_19_SDTest {

    @Test
    public void testCreateAesCipher() throws Exception {
        // Prepare a deterministic 128‑bit AES key
        byte[] keyBytes = new byte[16];
        for (int i = 0; i < keyBytes.length; i++) {
            keyBytes[i] = (byte) i; // 0x00,0x01,...0x0F
        }
        Key key = new SecretKeySpec(keyBytes, "AES");

        // Create an encrypt‑mode cipher via the method under test
        Cipher encryptCipher = EncryptionUtilities.createAesCipher(key, Cipher.ENCRYPT_MODE);
        assertNotNull("Encrypt cipher should not be null", encryptCipher);
        assertEquals("Cipher algorithm should be AES", "AES", encryptCipher.getAlgorithm());

        // Encrypt a known plaintext
        byte[] plain = "JUnitTestMessage".getBytes(StandardCharsets.UTF_8);
        byte[] encrypted = encryptCipher.doFinal(plain);
        assertNotNull("Encrypted data should not be null", encrypted);
        assertFalse("Encrypted data should differ from plaintext", java.util.Arrays.equals(plain, encrypted));

        // Create a decrypt‑mode cipher with the same key
        Cipher decryptCipher = EncryptionUtilities.createAesCipher(key, Cipher.DECRYPT_MODE);
        assertNotNull("Decrypt cipher should not be null", decryptCipher);
        assertEquals("Cipher algorithm should be AES", "AES", decryptCipher.getAlgorithm());

        // Decrypt and verify we obtain the original plaintext
        byte[] decrypted = decryptCipher.doFinal(encrypted);
        assertArrayEquals("Decrypted data must match original plaintext", plain, decrypted);
    }
}
