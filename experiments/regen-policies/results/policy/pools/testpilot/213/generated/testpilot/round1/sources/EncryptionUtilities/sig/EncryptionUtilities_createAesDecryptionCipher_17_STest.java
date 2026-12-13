package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;

import javax.crypto.Cipher;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

import static org.junit.Assert.*;

public class EncryptionUtilities_createAesDecryptionCipher_17_STest {

    /**
     * Verifies that {@code EncryptionUtilities.createAesDecryptionCipher(String)} returns a Cipher that can
     * correctly decrypt data encrypted with the matching encryption cipher. The test uses a 16‑byte key
     * (AES‑128) represented as a Base64 string, encrypts a known plaintext, then decrypts it and checks
     * that the original plaintext is recovered.
     */
    @Test
    public void testCreateAesDecryptionCipher() throws Exception {
        // ----- 1. Prepare a deterministic 16‑byte AES key and encode it as Base64 -----
        byte[] rawKey = "0123456789ABCDEF".getBytes(StandardCharsets.UTF_8); // 16 bytes
        String base64Key = Base64.getEncoder().encodeToString(rawKey);

        // ----- 2. Obtain the encryption cipher and encrypt a sample plaintext -----
        Cipher encryptCipher = EncryptionUtilities.createAesEncryptionCipher(base64Key);
        assertNotNull("Encryption cipher should not be null", encryptCipher);
        byte[] plainText = "The quick brown fox".getBytes(StandardCharsets.UTF_8);
        byte[] cipherText = encryptCipher.doFinal(plainText);
        assertNotNull("Cipher text should not be null", cipherText);
        assertTrue("Cipher text must be different from plain text", cipherText.length > 0 && !java.util.Arrays.equals(plainText, cipherText));

        // ----- 3. Obtain the decryption cipher using the same key -----
        Cipher decryptCipher = EncryptionUtilities.createAesDecryptionCipher(base64Key);
        assertNotNull("Decryption cipher should not be null", decryptCipher);

        // ----- 4. Decrypt the previously encrypted data -----
        byte[] decrypted = decryptCipher.doFinal(cipherText);
        assertNotNull("Decrypted data should not be null", decrypted);

        // ----- 5. Verify that the decrypted bytes match the original plaintext -----
        assertArrayEquals("Decrypted data must match the original plaintext", plainText, decrypted);
    }
}
