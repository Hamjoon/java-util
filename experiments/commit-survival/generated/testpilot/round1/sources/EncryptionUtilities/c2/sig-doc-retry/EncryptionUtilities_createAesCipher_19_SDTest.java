package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import org.hamcrest.Matchers;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.security.SecureRandom;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class EncryptionUtilities_createAesCipher_19_SDTest {

    @Test
    public void testCreateAesCipher() throws Exception {
        // Arrange: generate a random 128‑bit AES key
        byte[] keyBytes = new byte[16];
        new SecureRandom().nextBytes(keyBytes);
        SecretKeySpec key = new SecretKeySpec(keyBytes, "AES");

        // Act: create an encrypt‑mode cipher using the utility method
        Cipher encryptCipher = EncryptionUtilities.createAesCipher(key, Cipher.ENCRYPT_MODE);

        // Assert: basic properties of the returned cipher
        assertNotNull("Cipher should not be null", encryptCipher);
        assertEquals("Cipher algorithm should be AES", "AES", encryptCipher.getAlgorithm());

        // Encrypt a sample payload
        byte[] plainText = "JUnitTestPayload".getBytes(StandardCharsets.UTF_8);
        byte[] cipherText = encryptCipher.doFinal(plainText);
        assertNotNull("Cipher text should not be null", cipherText);
        assertThat("Cipher text should differ from plain text",
                cipherText, Matchers.not(Matchers.equalTo(plainText)));

        // Act: create a decrypt‑mode cipher with the same key
        Cipher decryptCipher = EncryptionUtilities.createAesCipher(key, Cipher.DECRYPT_MODE);

        // Decrypt and verify the original payload is recovered
        byte[] recovered = decryptCipher.doFinal(cipherText);
        assertArrayEquals("Decrypted data must match original plain text", plainText, recovered);
    }
}
