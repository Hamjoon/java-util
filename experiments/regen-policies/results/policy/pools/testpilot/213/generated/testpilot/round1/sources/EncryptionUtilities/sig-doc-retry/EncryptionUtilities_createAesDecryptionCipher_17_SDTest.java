package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

import static org.junit.Assert.*;

public class EncryptionUtilities_createAesDecryptionCipher_17_SDTest {

    @Test
    public void testCreateAesDecryptionCipher() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Deterministic 16‑byte AES key (128‑bit) encoded as Base64 – the format
        // expected by the utility method.
        byte[] rawKey = "0123456789ABCDEF".getBytes(StandardCharsets.UTF_8);
        String base64Key = Base64.getEncoder().encodeToString(rawKey);

        // Sample plaintext to encrypt/decrypt
        String plainText = "The quick brown fox jumps over the lazy dog";
        byte[] plainBytes = plainText.getBytes(StandardCharsets.UTF_8);

        // ----- Act -----------------------------------------------------------
        // Obtain the decryption cipher from the method under test. The utility
        // returns a Cipher that is already initialised for DECRYPT_MODE.
        Cipher decryptionCipher = EncryptionUtilities.createAesDecryptionCipher(base64Key);
        assertNotNull("Cipher should not be null", decryptionCipher);
        assertTrue("Cipher algorithm should start with AES",
                decryptionCipher.getAlgorithm().startsWith("AES"));

        // Build a matching encryption cipher.  If the decryption cipher uses a
        // mode that requires an IV (e.g., CBC), we must initialise the encryption
        // cipher with the *same* IV; otherwise we initialise it with just the key.
        SecretKeySpec keySpec = new SecretKeySpec(Base64.getDecoder().decode(base64Key), "AES");
        Cipher encryptionCipher = Cipher.getInstance(decryptionCipher.getAlgorithm());

        byte[] iv = decryptionCipher.getIV(); // may be null for ECB mode
        if (iv != null) {
            encryptionCipher.init(Cipher.ENCRYPT_MODE, keySpec, new IvParameterSpec(iv));
        } else {
            encryptionCipher.init(Cipher.ENCRYPT_MODE, keySpec);
        }

        // Encrypt the plaintext
        byte[] encrypted = encryptionCipher.doFinal(plainBytes);

        // Decrypt using the cipher returned by the utility method
        byte[] decrypted = decryptionCipher.doFinal(encrypted);

        // ----- Assert ---------------------------------------------------------
        // The decrypted bytes must match the original plaintext bytes
        assertArrayEquals("Decrypted data must equal original plaintext", plainBytes, decrypted);
    }
}
