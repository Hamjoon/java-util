package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

public class EncryptionUtilities_createAesDecryptionCipher_17_SBTest {

    @Test
    public void testCreateAesDecryptionCipher() throws Exception {
        // Arrange: a 16‑byte key suitable for AES‑128
        String key = "0123456789abcdef";
        byte[] keyBytes = key.getBytes(StandardCharsets.UTF_8);
        SecretKeySpec secretKey = new SecretKeySpec(keyBytes, "AES");

        // Create a standard AES encryption cipher (not using the utility under test)
        Cipher encryptCipher = Cipher.getInstance("AES");
        encryptCipher.init(Cipher.ENCRYPT_MODE, secretKey);

        // Sample plaintext
        byte[] plain = "HelloWorld".getBytes(StandardCharsets.UTF_8);

        // Act: encrypt the plaintext
        byte[] cipherText = encryptCipher.doFinal(plain);

        // Use the utility method to obtain a decryption cipher
        Cipher decryptCipher = EncryptionUtilities.createAesDecryptionCipher(key);

        // Verify that the cipher reports the expected algorithm
        assertEquals("AES", decryptCipher.getAlgorithm());

        // Act: decrypt the ciphertext
        byte[] decrypted = decryptCipher.doFinal(cipherText);

        // Assert: the decrypted bytes match the original plaintext
        assertArrayEquals(plain, decrypted);
    }
}
