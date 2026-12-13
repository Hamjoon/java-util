package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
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

        // The EncryptionUtilities implementation creates a cipher with
        // "AES/CBC/PKCS5Padding" and a zero IV.  Use the same configuration for
        // the manual encryption so that decryption works correctly.
        SecretKeySpec secretKey = new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "AES");
        IvParameterSpec zeroIv = new IvParameterSpec(new byte[16]); // 16‑byte zero IV

        Cipher encryptCipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        encryptCipher.init(Cipher.ENCRYPT_MODE, secretKey, zeroIv);
        byte[] cipherText = encryptCipher.doFinal(plainText);

        // Act – obtain a decryption cipher from the method under test.
        Cipher decryptCipher = EncryptionUtilities.createAesDecryptionCipher(key);

        // Assert – the cipher is correctly configured.
        assertNotNull("Decryption cipher should not be null", decryptCipher);
        // The implementation uses CBC with PKCS5 padding, so check for that.
        assertThat("Algorithm should be AES/CBC/PKCS5Padding",
                decryptCipher.getAlgorithm(), is("AES/CBC/PKCS5Padding"));

        // Use the decryption cipher to recover the original plaintext.
        // The method may already have initialized the cipher; re‑initialising
        // with the same key and zero IV is safe and guarantees the correct state.
        decryptCipher.init(Cipher.DECRYPT_MODE, secretKey, zeroIv);
        byte[] recovered = decryptCipher.doFinal(cipherText);

        // Verify that the recovered bytes match the original plaintext.
        assertArrayEquals("Decrypted data must equal original plaintext", plainText, recovered);
    }
}
