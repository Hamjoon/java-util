package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;

import javax.crypto.Cipher;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.assertEquals;

public class EncryptionUtilities_createAesDecryptionCipher_17_SBUTest {

    @Test
    public void testCreateAesDecryptionCipher() throws Exception {
        // Arrange – a password and a known plaintext
        String password = "s3cr3tP@ssw0rd!";
        String plainText = "The quick brown fox jumps over the lazy dog";

        // Act – encrypt with the encryption cipher
        Cipher encryptCipher = EncryptionUtilities.createAesEncryptionCipher(password);
        byte[] encrypted = encryptCipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));

        // Act – decrypt with the decryption cipher produced by the method under test
        Cipher decryptCipher = EncryptionUtilities.createAesDecryptionCipher(password);
        byte[] decrypted = decryptCipher.doFinal(encrypted);
        String roundTrip = new String(decrypted, StandardCharsets.UTF_8);

        // Assert – the round‑trip must reproduce the original plaintext
        assertEquals("Decrypted text should match the original plaintext", plainText, roundTrip);
    }
}
