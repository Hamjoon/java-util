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
        String key = "0011223344556677";                     // 16 characters → 16 bytes
        byte[] plainBytes = "HelloWorld".getBytes(StandardCharsets.UTF_8);

        // Build an encryption cipher using the same key and the standard AES/ECB/PKCS5Padding transformation
        SecretKeySpec secretKey = new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "AES");
        Cipher encryptCipher = Cipher.getInstance("AES/ECB/PKCS5Padding");
        encryptCipher.init(Cipher.ENCRYPT_MODE, secretKey);
        byte[] cipherBytes = encryptCipher.doFinal(plainBytes);

        // Act – obtain the decryption cipher from the method under test
        Cipher decryptCipher = EncryptionUtilities.createAesDecryptionCipher(key);
        byte[] recoveredBytes = decryptCipher.doFinal(cipherBytes);

        // Assert – the recovered plaintext must match the original
        assertArrayEquals("Decrypted bytes should equal the original plaintext", plainBytes, recoveredBytes);
    }
}
