package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import javax.crypto.Cipher;
import java.nio.charset.StandardCharsets;

public class EncryptionUtilities_createAesCipher_18_SDUTest {

    @Test
    public void testCreateAesCipher() throws Exception {
        // Arrange
        String password = "mySecretPassword";
        byte[] plainText = "Hello World!".getBytes(StandardCharsets.UTF_8);

        // Act – create an encrypt‑mode cipher and encrypt the data
        Cipher encryptCipher = EncryptionUtilities.createAesCipher(password, Cipher.ENCRYPT_MODE);
        assertNotNull("Encrypt cipher should not be null", encryptCipher);
        assertThat("Cipher algorithm must be AES/CBC/PKCS5Padding",
                encryptCipher.getAlgorithm(), Matchers.equalTo("AES/CBC/PKCS5Padding"));

        byte[] encrypted = encryptCipher.doFinal(plainText);
        assertNotNull("Encrypted data should not be null", encrypted);
        assertThat("Encrypted data should have positive length", encrypted.length, Matchers.greaterThan(0));

        // Capture the IV used for encryption (derived from the key)
        byte[] iv = encryptCipher.getIV();
        assertNotNull("IV should be derived and not null", iv);

        // Act – create a decrypt‑mode cipher with the same password
        Cipher decryptCipher = EncryptionUtilities.createAesCipher(password, Cipher.DECRYPT_MODE);
        assertNotNull("Decrypt cipher should not be null", decryptCipher);
        assertArrayEquals("IV used for decryption must match the encryption IV", iv, decryptCipher.getIV());

        // Decrypt and verify round‑trip integrity
        byte[] decrypted = decryptCipher.doFinal(encrypted);
        assertArrayEquals("Decrypted data must match the original plaintext", plainText, decrypted);
    }
}
