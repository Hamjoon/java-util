package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link EncryptionUtilities#createAesDecryptionCipher(String)}.
 */
public class EncryptionUtilities_createAesDecryptionCipher_17_STest {

    @Test
    public void testCreateAesDecryptionCipher() throws Exception {
        // Arrange – a 16‑byte AES key (128‑bit) expressed as a simple ASCII string.
        // The implementation under test is expected to treat the string as raw bytes.
        String keyString = "0123456789ABCDEF";               // 16 characters = 16 bytes
        byte[] keyBytes = keyString.getBytes(StandardCharsets.UTF_8);
        SecretKeySpec keySpec = new SecretKeySpec(keyBytes, "AES");

        // Create a standard encryption cipher that we know works.
        Cipher encryptCipher = Cipher.getInstance("AES/ECB/PKCS5Padding");
        encryptCipher.init(Cipher.ENCRYPT_MODE, keySpec);

        // Sample plaintext.
        String plainText = "The quick brown fox jumps over the lazy dog";
        byte[] plainBytes = plainText.getBytes(StandardCharsets.UTF_8);

        // Act – encrypt the plaintext.
        byte[] encrypted = encryptCipher.doFinal(plainBytes);

        // Use the method under test to obtain a decryption cipher.
        Cipher decryptCipher = EncryptionUtilities.createAesDecryptionCipher(keyString);

        // Assert – the returned cipher must be non‑null and configured for AES.
        assertNotNull("Decryption cipher should not be null", decryptCipher);
        assertTrue("Cipher algorithm should start with AES", decryptCipher.getAlgorithm().startsWith("AES"));

        // Decrypt the data and verify we get the original plaintext back.
        byte[] decrypted = decryptCipher.doFinal(encrypted);
        String recovered = new String(decrypted, StandardCharsets.UTF_8);
        assertEquals("Decrypted text must match original plaintext", plainText, recovered);
    }
}
