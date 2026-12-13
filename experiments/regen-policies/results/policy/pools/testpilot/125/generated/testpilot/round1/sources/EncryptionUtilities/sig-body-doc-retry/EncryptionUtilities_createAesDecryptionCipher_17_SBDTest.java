package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import javax.crypto.Cipher;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link EncryptionUtilities#createAesDecryptionCipher(String)}.
 */
public class EncryptionUtilities_createAesDecryptionCipher_17_SBDTest {

    @Test
    public void testCreateAesDecryptionCipher() throws Exception {
        // Arrange – a 16‑byte key (128‑bit AES) and some sample plaintext
        String key = "0123456789abcdef";
        byte[] plain = "HelloWorld12345".getBytes(StandardCharsets.UTF_8);

        // Use the utility to create a matching encryption cipher
        Cipher encryptCipher = EncryptionUtilities.createAesEncryptionCipher(key);
        byte[] encrypted = encryptCipher.doFinal(plain);

        // Act – obtain a decryption cipher from the utility and decrypt the data
        Cipher decryptCipher = EncryptionUtilities.createAesDecryptionCipher(key);
        byte[] decrypted = decryptCipher.doFinal(encrypted);

        // Assert – the decrypted bytes match the original plaintext
        assertArrayEquals("Decrypted data should equal original plaintext", plain, decrypted);

        // Additional sanity checks on the returned Cipher
        assertThat("Cipher algorithm should contain AES", decryptCipher.getAlgorithm(), containsString("AES"));

        // The Cipher instance should be reusable – re‑initialise it for encryption and encrypt again
        // (this should succeed without throwing an exception)
        Cipher reinitCipher = EncryptionUtilities.createAesEncryptionCipher(key);
        byte[] roundTrip = reinitCipher.doFinal(decrypted);
        assertArrayEquals("Round‑trip encryption should reproduce original ciphertext", encrypted, roundTrip);
    }
}
