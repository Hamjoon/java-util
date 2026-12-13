package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import javax.crypto.spec.IvParameterSpec;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

public class EncryptionUtilities_createAesEncryptionCipher_16_STest {

    @Test
    public void testCreateAesEncryptionCipher() throws Exception {
        // Arrange: a 16‑byte key (128‑bit AES) and a sample plaintext
        String key = "1234567890ABCDEF";               // 16 characters = 16 bytes
        byte[] plaintext = "HelloWorld".getBytes(StandardCharsets.UTF_8);

        // Act: create the encryption cipher via the utility method
        Cipher encryptCipher = EncryptionUtilities.createAesEncryptionCipher(key);

        // Assert: basic sanity checks on the returned Cipher
        assertNotNull("Cipher should not be null", encryptCipher);
        // The utility creates a cipher with a transformation that includes mode/padding,
        // e.g. "AES/CBC/PKCS5Padding".  We only need to verify that the base algorithm is AES.
        assertTrue("Cipher algorithm should start with AES",
                encryptCipher.getAlgorithm().startsWith("AES"));

        // Encrypt the plaintext
        byte[] encrypted = encryptCipher.doFinal(plaintext);
        assertNotNull("Encrypted data should not be null", encrypted);
        assertFalse("Encrypted data should differ from plaintext",
                Arrays.equals(plaintext, encrypted));

        // Decrypt using a manually created AES cipher with the same key and IV
        // Use the same transformation as the encryption cipher
        Cipher decryptCipher = Cipher.getInstance(encryptCipher.getAlgorithm());
        SecretKeySpec secretKey = new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "AES");
        // The encryption cipher generated an IV during init; reuse it for decryption
        IvParameterSpec ivSpec = new IvParameterSpec(encryptCipher.getIV());
        decryptCipher.init(Cipher.DECRYPT_MODE, secretKey, ivSpec);
        byte[] decrypted = decryptCipher.doFinal(encrypted);

        // Verify that decryption restores the original plaintext
        assertArrayEquals("Decrypted data must match original plaintext", plaintext, decrypted);
    }
}
