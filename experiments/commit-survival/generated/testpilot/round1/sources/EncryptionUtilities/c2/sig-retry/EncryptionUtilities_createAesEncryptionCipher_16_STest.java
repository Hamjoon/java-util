package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import javax.crypto.Cipher;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link EncryptionUtilities#createAesEncryptionCipher(String)}.
 */
public class EncryptionUtilities_createAesEncryptionCipher_16_STest {

    @Test
    public void testCreateAesEncryptionCipher() throws Exception {
        // Arrange – a deterministic key (the method under test will derive a SecretKeySpec from this)
        String key = "my‑test‑aes‑key‑12345";

        // Act – create the encryption cipher
        Cipher encryptCipher = EncryptionUtilities.createAesEncryptionCipher(key);

        // Assert – basic sanity checks on the returned Cipher
        assertNotNull("Cipher should not be null", encryptCipher);
        // The actual algorithm string includes mode and padding.
        assertEquals("Cipher algorithm should be AES/CBC/PKCS5Padding",
                     "AES/CBC/PKCS5Padding", encryptCipher.getAlgorithm());

        // Encrypt a known plaintext
        String plainText = "The quick brown fox jumps over the lazy dog";
        byte[] encrypted = encryptCipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));

        // The encrypted payload must be non‑empty and a multiple of the AES block size (16 bytes)
        assertNotNull("Encrypted data should not be null", encrypted);
        assertThat("Encrypted data length should be > 0", encrypted.length, Matchers.greaterThan(0));
        assertEquals("Encrypted length should be a multiple of 16", 0, encrypted.length % 16);

        // Decrypt using the complementary utility to verify round‑trip correctness
        Cipher decryptCipher = EncryptionUtilities.createAesDecryptionCipher(key);
        byte[] decrypted = decryptCipher.doFinal(encrypted);
        String roundTrip = new String(decrypted, StandardCharsets.UTF_8);

        assertEquals("Decrypted text must match the original plaintext", plainText, roundTrip);
    }
}
