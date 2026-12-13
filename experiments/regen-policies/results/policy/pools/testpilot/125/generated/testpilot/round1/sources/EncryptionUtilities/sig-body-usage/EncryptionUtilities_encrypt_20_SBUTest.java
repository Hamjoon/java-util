package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class EncryptionUtilities_encrypt_20_SBUTest {

    @Test
    public void testEncrypt() {
        // Arrange
        String key = "testKey123";
        String original = "Hello World!";

        // Act
        String encrypted = EncryptionUtilities.encrypt(key, original);

        // Assert basic contract
        assertNotNull("Encrypted value should not be null", encrypted);
        assertNotEquals("Encrypted value should differ from the original text", original, encrypted);

        // Verify round‑trip decryption returns the original content
        String decrypted = EncryptionUtilities.decrypt(key, encrypted);
        assertEquals("Decrypted value should match the original text", original, decrypted);

        // Additional sanity check: encrypting an empty string should round‑trip correctly
        String emptyEncrypted = EncryptionUtilities.encrypt(key, "");
        assertNotNull("Encrypted empty string should not be null", emptyEncrypted);
        String emptyDecrypted = EncryptionUtilities.decrypt(key, emptyEncrypted);
        assertEquals("Decrypted empty string should be empty", "", emptyDecrypted);
    }
}
