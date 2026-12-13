package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link EncryptionUtilities#createAesDecryptionCipher(String)}.
 */
public class EncryptionUtilities_createAesDecryptionCipher_17_SBTest {

    @Test
    public void testCreateAesDecryptionCipher() throws Exception {
        // Arrange – a 16‑byte key (AES‑128) and a simple plaintext.
        String key = "1234567890ABCDEF";               // 16 characters → 16 bytes
        byte[] plainText = "The quick brown fox".getBytes(StandardCharsets.UTF_8);

        // Manually encrypt the plaintext using the same key and algorithm.
        SecretKeySpec secretKey = new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "AES");
        Cipher encryptCipher = Cipher.getInstance("AES");
        encryptCipher.init(Cipher.ENCRYPT_MODE, secretKey);
        byte[] cipherText = encryptCipher.doFinal(plainText);

        // Act – obtain a decryption cipher from the method under test.
        Cipher decryptCipher = EncryptionUtilities.createAesDecryptionCipher(key);

        // Assert – the cipher is correctly configured.
        assertNotNull("Decryption cipher should not be null", decryptCipher);
        assertThat(decryptCipher.getAlgorithm(), is("AES"));

        // Use the decryption cipher to recover the original plaintext.
        decryptCipher.init(Cipher.DECRYPT_MODE, secretKey);
        byte[] recovered = decryptCipher.doFinal(cipherText);

        // Verify that the recovered bytes match the original plaintext.
        assertArrayEquals("Decrypted data must equal original plaintext", plainText, recovered);
    }
}
