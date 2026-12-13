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
public class EncryptionUtilities_createAesEncryptionCipher_16_SBDTest {

    @Test
    public void testCreateAesEncryptionCipher() throws Exception {
        // Arrange – a deterministic key (16 characters = 128‑bit when UTF‑8 encoded)
        String key = "testkey12345678";

        // Act – create the AES encryption cipher
        Cipher cipher = EncryptionUtilities.createAesEncryptionCipher(key);

        // Assert – basic sanity checks
        assertNotNull("Cipher should not be null", cipher);
        // The implementation uses AES with CBC mode and PKCS5 padding.
        // Verify that the algorithm string starts with "AES".
        assertTrue("Cipher algorithm should start with AES", cipher.getAlgorithm().startsWith("AES"));

        // The Cipher class does not expose its mode directly, but attempting an encryption
        // in ENCRYPT_MODE should succeed without throwing IllegalStateException.
        byte[] plain = "HelloWorld".getBytes(StandardCharsets.UTF_8);
        byte[] encrypted = cipher.doFinal(plain);

        assertNotNull("Encrypted data should not be null", encrypted);
        assertThat("Encrypted data should have a positive length", encrypted.length, Matchers.greaterThan(0));
    }
}
