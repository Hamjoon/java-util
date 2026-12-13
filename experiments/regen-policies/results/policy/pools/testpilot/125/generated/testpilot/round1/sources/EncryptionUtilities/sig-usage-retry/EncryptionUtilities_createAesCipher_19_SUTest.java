package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.security.Key;
import java.nio.charset.StandardCharsets;

public class EncryptionUtilities_createAesCipher_19_SUTest {

    @Test
    public void testCreateAesCipher() throws Exception {
        // Prepare a deterministic 128‑bit AES key (16 bytes of zeros)
        byte[] keyBytes = new byte[16];
        Key key = new SecretKeySpec(keyBytes, "AES");

        // Create encryption cipher via the SUT
        Cipher encryptCipher = EncryptionUtilities.createAesCipher(key, Cipher.ENCRYPT_MODE);
        assertNotNull("Encryption cipher should not be null", encryptCipher);
        // The SUT creates a cipher with the transformation "AES/CBC/PKCS5Padding"
        assertEquals("Cipher algorithm must be AES/CBC/PKCS5Padding",
                     "AES/CBC/PKCS5Padding", encryptCipher.getAlgorithm());

        // Encrypt a known plaintext
        byte[] plaintext = "HelloWorld".getBytes(StandardCharsets.UTF_8);
        byte[] encrypted = encryptCipher.doFinal(plaintext);
        assertNotNull("Encrypted data should not be null", encrypted);
        assertThat("Encrypted data should have positive length", encrypted.length, Matchers.greaterThan(0));

        // Create decryption cipher via the SUT
        Cipher decryptCipher = EncryptionUtilities.createAesCipher(key, Cipher.DECRYPT_MODE);
        assertNotNull("Decryption cipher should not be null", decryptCipher);
        assertEquals("Cipher algorithm must be AES/CBC/PKCS5Padding",
                     "AES/CBC/PKCS5Padding", decryptCipher.getAlgorithm());

        // Decrypt and verify round‑trip integrity
        byte[] decrypted = decryptCipher.doFinal(encrypted);
        assertArrayEquals("Decrypted data must match original plaintext", plaintext, decrypted);
    }
}
