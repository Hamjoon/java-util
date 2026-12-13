package com.cedarsoftware.util;

import org.junit.Test;

import javax.crypto.Cipher;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link EncryptionUtilities#createAesDecryptionCipher(String)}.
 *
 * The original test built the encryption cipher manually using the default
 * transformation ("AES/ECB/PKCS5Padding").  The implementation of
 * {@code EncryptionUtilities.createAesDecryptionCipher(String)} uses a
 * different transformation (AES/CBC/PKCS5Padding with a zero IV).  Because the
 * transformations (and IVs) differed, decryption failed with a
 * {@code BadPaddingException}.
 *
 * This fixed test now creates the encryption cipher via the matching utility
 * method {@link EncryptionUtilities#createAesEncryptionCipher(String)} so
 * that both encryption and decryption use the exact same algorithm,
 * mode, padding, and IV.
 */
public class EncryptionUtilities_createAesDecryptionCipher_17_STest {

    @Test
    public void testCreateAesDecryptionCipher() throws Exception {
        // Arrange: a 16‑byte (128‑bit) key and a simple plaintext.
        final String key = "0123456789abcdef";               // 16 chars → 16 bytes (AES‑128)
        final String plainText = "HelloWorld";

        // Use the utility to create a matching encryption cipher.
        Cipher encryptCipher = EncryptionUtilities.createAesEncryptionCipher(key);
        byte[] cipherText = encryptCipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));

        // Obtain the decryption cipher from the method under test.
        Cipher decryptCipher = EncryptionUtilities.createAesDecryptionCipher(key);
        byte[] decryptedBytes = decryptCipher.doFinal(cipherText);
        String decryptedText = new String(decryptedBytes, StandardCharsets.UTF_8);

        // Assert: the decrypted text matches the original plaintext.
        assertEquals("Decrypted text should equal the original plaintext", plainText, decryptedText);
    }
}
