package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

public class EncryptionUtilities_createAesEncryptionCipher_16_SBTest {

    @Test
    public void testCreateAesEncryptionCipher() throws Exception {
        // Arrange: a 16‑byte key (AES‑128) and a sample plaintext
        String key = "mySecretKey12345";               // 16 characters = 16 bytes in UTF‑8
        byte[] plainBytes = "The quick brown fox".getBytes(StandardCharsets.UTF_8);

        // Act: obtain the encryption cipher from the utility class
        Cipher encryptCipher = EncryptionUtilities.createAesEncryptionCipher(key);
        assertNotNull("Cipher should not be null", encryptCipher);
        assertEquals("Cipher algorithm must be AES", "AES", encryptCipher.getAlgorithm());

        // Encrypt the plaintext
        byte[] cipherBytes = encryptCipher.doFinal(plainBytes);
        assertNotNull("Encrypted bytes should not be null", cipherBytes);
        assertFalse("Encrypted bytes should differ from plaintext", java.util.Arrays.equals(plainBytes, cipherBytes));

        // Decrypt using a standard JCE Cipher initialised with the same key
        SecretKeySpec secretKey = new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "AES");
        Cipher decryptCipher = Cipher.getInstance("AES");
        decryptCipher.init(Cipher.DECRYPT_MODE, secretKey);
        byte[] recoveredBytes = decryptCipher.doFinal(cipherBytes);

        // Assert: the recovered plaintext matches the original
        assertArrayEquals("Decrypted bytes must match original plaintext", plainBytes, recoveredBytes);
    }
}
