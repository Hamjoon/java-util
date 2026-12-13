package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;

import javax.crypto.Cipher;
import javax.crypto.BadPaddingException;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class EncryptionUtilities_createAesCipher_18_SDUTest {

    @Test
    public void testCreateAesCipher() throws Exception {
        // Arrange
        String password = "testPassword123";
        String plainText = "HelloWorld";

        // Act – create an encrypt‑mode cipher and verify its configuration
        Cipher encryptCipher = EncryptionUtilities.createAesCipher(password, Cipher.ENCRYPT_MODE);
        assertNotNull("Encrypt cipher should not be null", encryptCipher);
        // The transformation used by the utility is documented as AES/CBC/PKCS5Padding
        assertEquals("Cipher transformation should be AES/CBC/PKCS5Padding",
                "AES/CBC/PKCS5Padding", encryptCipher.getAlgorithm());

        // Encrypt the plaintext
        byte[] encrypted = encryptCipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));
        assertNotNull("Encrypted data should not be null", encrypted);
        assertTrue("Encrypted data should have non‑zero length", encrypted.length > 0);

        // Act – create a decrypt‑mode cipher with the same password
        Cipher decryptCipher = EncryptionUtilities.createAesCipher(password, Cipher.DECRYPT_MODE);
        assertNotNull("Decrypt cipher should not be null", decryptCipher);
        assertEquals("Cipher transformation should be AES/CBC/PKCS5Padding",
                "AES/CBC/PKCS5Padding", decryptCipher.getAlgorithm());

        // Decrypt and verify round‑trip
        byte[] decrypted = decryptCipher.doFinal(encrypted);
        String roundTrip = new String(decrypted, StandardCharsets.UTF_8);
        assertEquals("Decrypted text should match original plaintext", plainText, roundTrip);

        // Negative test – decryption with a wrong password must fail
        Cipher wrongDecryptCipher = EncryptionUtilities.createAesCipher("wrongPassword", Cipher.DECRYPT_MODE);
        try {
            wrongDecryptCipher.doFinal(encrypted);
            fail("Decryption with an incorrect password should throw BadPaddingException");
        } catch (BadPaddingException expected) {
            // Expected path – the padding check fails because the key/IV are wrong
        }
    }
}
