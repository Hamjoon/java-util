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
        // Arrange – a 16‑byte key (AES‑128) and a simple plaintext
        String key = "0123456789abcdef";
        byte[] keyBytes = key.getBytes(StandardCharsets.UTF_8);
        SecretKeySpec secretKey = new SecretKeySpec(keyBytes, "AES");

        byte[] plain = "HelloWorld".getBytes(StandardCharsets.UTF_8);

        // Act – encrypt with a standard Java Cipher, then decrypt with the method under test
        Cipher encryptCipher = Cipher.getInstance("AES");
        encryptCipher.init(Cipher.ENCRYPT_MODE, secretKey);
        byte[] cipherText = encryptCipher.doFinal(plain);

        Cipher decryptCipher = EncryptionUtilities.createAesDecryptionCipher(key);
        byte[] decrypted = decryptCipher.doFinal(cipherText);

        // Assert – the decrypted bytes match the original plaintext
        assertArrayEquals("Decrypted data should equal original plaintext", plain, decrypted);

        // Additionally verify that the returned Cipher is configured for AES
        assertEquals("Cipher algorithm should be AES", "AES", decryptCipher.getAlgorithm());
    }
}
