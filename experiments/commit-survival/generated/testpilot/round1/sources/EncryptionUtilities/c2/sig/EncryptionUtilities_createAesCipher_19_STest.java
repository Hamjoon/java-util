package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.security.Key;

public class EncryptionUtilities_createAesCipher_19_STest {

    @Test
    public void testCreateAesCipher() throws Exception {
        // Arrange: create a deterministic 128‑bit AES key
        byte[] keyBytes = new byte[16]; // all zeros – deterministic for the test
        Key key = new SecretKeySpec(keyBytes, "AES");

        // Act: obtain encrypt and decrypt Cipher instances via the utility method
        Cipher encryptCipher = EncryptionUtilities.createAesCipher(key, Cipher.ENCRYPT_MODE);
        Cipher decryptCipher = EncryptionUtilities.createAesCipher(key, Cipher.DECRYPT_MODE);

        // Verify that the returned Cipher objects are configured for AES
        assertEquals("AES", encryptCipher.getAlgorithm());
        assertEquals("AES", decryptCipher.getAlgorithm());

        // Perform a round‑trip encryption/decryption
        String original = "JUnit4‑AES‑Test";
        byte[] plaintext = original.getBytes("UTF-8");

        byte[] ciphertext = encryptCipher.doFinal(plaintext);
        byte[] recovered   = decryptCipher.doFinal(ciphertext);
        String roundTrip   = new String(recovered, "UTF-8");

        // Assert that the decrypted text matches the original plaintext
        assertEquals(original, roundTrip);
    }
}
