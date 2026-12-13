package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.security.Key;
import java.security.MessageDigest;
import java.util.Arrays;
import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

public class EncryptionUtilities_createAesCipher_19_SBUTest {

    @Test
    public void testCreateAesCipher() throws Exception {
        // Prepare a deterministic 128‑bit key
        byte[] keyBytes = "0123456789abcdef".getBytes(StandardCharsets.UTF_8);
        Key key = new SecretKeySpec(keyBytes, "AES");

        // Compute the expected IV (MD5 of the key bytes)
        MessageDigest md = MessageDigest.getInstance("MD5");
        md.update(keyBytes);
        byte[] expectedIv = md.digest();

        // Create an encryption cipher using the utility method
        Cipher encryptCipher = EncryptionUtilities.createAesCipher(key, Cipher.ENCRYPT_MODE);

        // Verify algorithm name
        assertEquals("AES/CBC/PKCS5Padding", encryptCipher.getAlgorithm());

        // Verify that the IV used by the cipher matches the expected MD5‑derived IV
        assertTrue("IV does not match expected MD5 digest", Arrays.equals(expectedIv, encryptCipher.getIV()));

        // Encrypt a sample plaintext
        byte[] plaintext = "Hello World!".getBytes(StandardCharsets.UTF_8);
        byte[] ciphertext = encryptCipher.doFinal(plaintext);
        assertNotNull(ciphertext);
        assertFalse("Ciphertext should differ from plaintext", Arrays.equals(plaintext, ciphertext));

        // Create a decryption cipher using the same key
        Cipher decryptCipher = EncryptionUtilities.createAesCipher(key, Cipher.DECRYPT_MODE);

        // Verify that the decryption cipher uses the same IV
        assertTrue("Decryption IV does not match expected MD5 digest", Arrays.equals(expectedIv, decryptCipher.getIV()));

        // Decrypt and verify we obtain the original plaintext
        byte[] recovered = decryptCipher.doFinal(ciphertext);
        assertArrayEquals("Decrypted data does not match original plaintext", plaintext, recovered);
    }
}
