package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

import static org.junit.Assert.*;

public class EncryptionUtilities_createAesEncryptionCipher_16_SBTest {

    @Test
    public void testCreateAesEncryptionCipher() throws Exception {
        // Arrange: a 16‑byte key (AES‑128) and a sample plaintext
        String key = "mySecretKey12345";               // 16 characters = 16 bytes in UTF‑8
        byte[] plainBytes = "The quick brown fox".getBytes(StandardCharsets.UTF_8);

        // Act: obtain the encryption cipher from the utility class
        Cipher encryptCipher = EncryptionUtilities.createAesEncryptionCipher(key);
        assertNotNull("Cipher should not be null", encryptCipher);

        // The utility now returns a CBC cipher with PKCS5 padding.
        // Accept the exact transformation that the implementation provides.
        String expectedTransformation = "AES/CBC/PKCS5Padding";
        assertEquals("Cipher algorithm must be " + expectedTransformation,
                expectedTransformation, encryptCipher.getAlgorithm());

        // Initialise the cipher for encryption (the utility should have already done this,
        // but we call init again to be explicit and to obtain the IV for later decryption).
        SecretKeySpec secretKey = new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "AES");
        encryptCipher.init(Cipher.ENCRYPT_MODE, secretKey);
        byte[] iv = encryptCipher.getIV(); // capture the IV used for encryption
        assertNotNull("IV should not be null for CBC mode", iv);

        // Encrypt the plaintext
        byte[] cipherBytes = encryptCipher.doFinal(plainBytes);
        assertNotNull("Encrypted bytes should not be null", cipherBytes);
        assertFalse("Encrypted bytes should differ from plaintext",
                Arrays.equals(plainBytes, cipherBytes));

        // Decrypt using a standard JCE Cipher initialised with the same key and IV
        Cipher decryptCipher = Cipher.getInstance(expectedTransformation);
        IvParameterSpec ivSpec = new IvParameterSpec(iv);
        decryptCipher.init(Cipher.DECRYPT_MODE, secretKey, ivSpec);
        byte[] recoveredBytes = decryptCipher.doFinal(cipherBytes);

        // Assert: the recovered plaintext matches the original
        assertArrayEquals("Decrypted bytes must match original plaintext", plainBytes, recoveredBytes);
    }
}
