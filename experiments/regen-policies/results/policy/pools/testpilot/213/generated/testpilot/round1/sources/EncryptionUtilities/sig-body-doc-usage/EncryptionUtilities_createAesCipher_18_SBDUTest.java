package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;

import javax.crypto.Cipher;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class EncryptionUtilities_createAesCipher_18_SBDUTest {

    @Test
    public void testCreateAesCipher() throws Exception {
        // Arrange
        String password = "testPassword123!";
        String original = "The quick brown fox jumps over the lazy dog";

        // Act – create encryption cipher and encrypt the data
        Cipher encryptCipher = EncryptionUtilities.createAesCipher(password, Cipher.ENCRYPT_MODE);
        assertNotNull("Encryption cipher should not be null", encryptCipher);
        byte[] encrypted = encryptCipher.doFinal(original.getBytes(StandardCharsets.UTF_8));
        assertNotNull("Encrypted bytes should not be null", encrypted);
        assertTrue("Encrypted data should have length > 0", encrypted.length > 0);

        // Act – create decryption cipher and decrypt the data
        Cipher decryptCipher = EncryptionUtilities.createAesCipher(password, Cipher.DECRYPT_MODE);
        assertNotNull("Decryption cipher should not be null", decryptCipher);
        byte[] decrypted = decryptCipher.doFinal(encrypted);
        assertNotNull("Decrypted bytes should not be null", decrypted);
        String roundTrip = new String(decrypted, StandardCharsets.UTF_8);

        // Assert – round‑trip yields the original plaintext
        assertEquals("Decrypted text must match the original", original, roundTrip);
    }
}
