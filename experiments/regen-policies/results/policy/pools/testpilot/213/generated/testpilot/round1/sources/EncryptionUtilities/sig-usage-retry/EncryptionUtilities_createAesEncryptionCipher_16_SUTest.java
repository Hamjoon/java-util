package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;

import javax.crypto.Cipher;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

import static org.junit.Assert.*;

public class EncryptionUtilities_createAesEncryptionCipher_16_SUTest {

    @Test
    public void testCreateAesEncryptionCipher() throws Exception {
        // Arrange
        String key = "mySecretPassword";

        // Act – create the encryption cipher
        Cipher encryptCipher = EncryptionUtilities.createAesEncryptionCipher(key);

        // Assert – basic non‑null checks
        assertNotNull("Cipher should not be null", encryptCipher);
        assertEquals("Cipher algorithm must be AES/CBC/PKCS5Padding",
                "AES/CBC/PKCS5Padding", encryptCipher.getAlgorithm());

        // Compute the expected IV.
        // The current EncryptionUtilities implementation derives the IV from the
        // second half of a SHA‑256 hash of the password (first 16 bytes for the key,
        // next 16 bytes for the IV).  Replicate that logic here.
        MessageDigest sha256 = MessageDigest.getInstance("SHA-256");
        byte[] hash = sha256.digest(key.getBytes(StandardCharsets.UTF_8));
        byte[] expectedIv = new byte[16];
        System.arraycopy(hash, 16, expectedIv, 0, 16);

        // Assert – IV derived from the key matches the implementation's IV
        assertArrayEquals("IV must be derived from SHA‑256(key) (bytes 16‑31)",
                expectedIv, encryptCipher.getIV());

        // Verify that the cipher can actually encrypt data
        byte[] plain = "Hello, EncryptionUtilities!".getBytes(StandardCharsets.UTF_8);
        byte[] encrypted = encryptCipher.doFinal(plain);
        assertNotNull("Encrypted data must not be null", encrypted);
        assertTrue("Encrypted data should be longer than plain text due to padding",
                encrypted.length > plain.length);

        // Decrypt with the corresponding decryption cipher to ensure round‑trip works
        Cipher decryptCipher = EncryptionUtilities.createAesDecryptionCipher(key);
        byte[] decrypted = decryptCipher.doFinal(encrypted);
        assertArrayEquals("Decrypted data must match original plaintext", plain, decrypted);
    }
}
