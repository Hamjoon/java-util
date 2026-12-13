package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.security.Key;

import static org.junit.Assert.*;

public class EncryptionUtilities_createAesCipher_19_STest {

    @Test
    public void testCreateAesCipher() throws Exception {
        // Arrange: create a deterministic 128‑bit AES key (all zeros)
        byte[] keyBytes = new byte[16];
        Key key = new SecretKeySpec(keyBytes, "AES");

        // Act: obtain encrypt and decrypt Cipher instances via the utility method
        Cipher encryptCipher = EncryptionUtilities.createAesCipher(key, Cipher.ENCRYPT_MODE);
        Cipher decryptCipher = EncryptionUtilities.createAesCipher(key, Cipher.DECRYPT_MODE);

        // Verify that the returned Cipher objects are configured for AES (mode/padding may vary)
        assertTrue("Encrypt cipher should be an AES cipher", encryptCipher.getAlgorithm().startsWith("AES"));
        assertTrue("Decrypt cipher should be an AES cipher", decryptCipher.getAlgorithm().startsWith("AES"));

        // The utility creates a Cipher in CBC mode with a random IV.
        // Capture the IV from the encrypt cipher and reuse it for decryption.
        byte[] iv = encryptCipher.getIV();
        assertNotNull("IV must not be null", iv);
        decryptCipher.init(Cipher.DECRYPT_MODE, key, new IvParameterSpec(iv));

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
