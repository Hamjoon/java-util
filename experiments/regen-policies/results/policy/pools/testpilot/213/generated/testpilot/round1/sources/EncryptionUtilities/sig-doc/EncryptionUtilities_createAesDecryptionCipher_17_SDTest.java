package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

import static org.junit.Assert.*;

public class EncryptionUtilities_createAesDecryptionCipher_17_SDTest {

    @Test
    public void testCreateAesDecryptionCipher() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Create a deterministic 16‑byte AES key and encode it as Base64 (the
        // format expected by the utility method).
        byte[] rawKey = "0123456789ABCDEF".getBytes(StandardCharsets.UTF_8); // 16 bytes = 128‑bit key
        String base64Key = Base64.getEncoder().encodeToString(rawKey);

        // Sample plaintext to encrypt/decrypt
        String plainText = "The quick brown fox jumps over the lazy dog";
        byte[] plainBytes = plainText.getBytes(StandardCharsets.UTF_8);

        // ----- Act -----------------------------------------------------------
        // Obtain the decryption cipher from the method under test
        Cipher decryptionCipher = EncryptionUtilities.createAesDecryptionCipher(base64Key);

        // Verify that the cipher reports an AES algorithm (the exact transformation
        // may include mode/padding, e.g., "AES/ECB/PKCS5Padding").
        assertNotNull("Cipher should not be null", decryptionCipher);
        assertTrue("Cipher algorithm should start with AES", decryptionCipher.getAlgorithm().startsWith("AES"));

        // Build a matching encryption cipher manually using the same key and
        // transformation reported by the decryption cipher.
        Cipher encryptionCipher = Cipher.getInstance(decryptionCipher.getAlgorithm());
        SecretKeySpec keySpec = new SecretKeySpec(Base64.getDecoder().decode(base64Key), "AES");
        encryptionCipher.init(Cipher.ENCRYPT_MODE, keySpec);

        // Encrypt the plaintext
        byte[] encrypted = encryptionCipher.doFinal(plainBytes);

        // Decrypt using the cipher returned by the utility method
        byte[] decrypted = decryptionCipher.doFinal(encrypted);

        // ----- Assert ---------------------------------------------------------
        // The decrypted bytes must match the original plaintext bytes
        assertArrayEquals("Decrypted data must equal original plaintext", plainBytes, decrypted);
    }
}
