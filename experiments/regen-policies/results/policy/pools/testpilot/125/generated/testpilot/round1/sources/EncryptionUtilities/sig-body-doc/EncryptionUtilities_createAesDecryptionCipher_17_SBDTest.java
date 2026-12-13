package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

/**
 * Tests for {@link EncryptionUtilities#createAesDecryptionCipher(String)}.
 */
public class EncryptionUtilities_createAesDecryptionCipher_17_SBDTest {

    @Test
    public void testCreateAesDecryptionCipher() throws Exception {
        // Arrange – a 16‑byte key (128‑bit AES) and some sample plaintext
        String key = "0123456789abcdef";
        byte[] plain = "HelloWorld12345".getBytes(StandardCharsets.UTF_8);

        // Build a standard AES encryption cipher (same algorithm the utility is expected to use)
        Cipher encryptCipher = Cipher.getInstance("AES/ECB/PKCS5Padding");
        SecretKeySpec secretKey = new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "AES");
        encryptCipher.init(Cipher.ENCRYPT_MODE, secretKey);

        // Act – encrypt the plaintext, then obtain a decryption cipher from the utility
        byte[] encrypted = encryptCipher.doFinal(plain);
        Cipher decryptCipher = EncryptionUtilities.createAesDecryptionCipher(key);
        byte[] decrypted = decryptCipher.doFinal(encrypted);

        // Assert – the decrypted bytes match the original plaintext
        assertArrayEquals("Decrypted data should equal original plaintext", plain, decrypted);

        // Additional sanity checks on the returned Cipher
        assertThat("Cipher algorithm should contain AES", decryptCipher.getAlgorithm(), containsString("AES"));
        // The Cipher instance should be initialized for decryption; attempting to encrypt should fail
        try {
            decryptCipher.init(Cipher.ENCRYPT_MODE, secretKey);
            fail("Cipher obtained from createAesDecryptionCipher should not be usable for encryption without re‑initialisation");
        } catch (Exception ignored) {
            // Expected – the cipher is already initialized for decryption
        }
    }
}
