package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class EncryptionUtilities_decrypt_22_SBDUTest {

    @Test
    public void testDecrypt() {
        // Arrange: a known key and clear‑text
        String key = "mySecretKey12345";
        String clearText = "Sensitive information!";

        // Act: encrypt the clear‑text
        String encrypted = EncryptionUtilities.encrypt(key, clearText);

        // Assert: encryption produced a non‑null, non‑identical hex string
        assertNotNull("Encrypted value should not be null", encrypted);
        assertNotEquals("Encrypted value should differ from clear text", clearText, encrypted);

        // Act & Assert: decrypt with the correct key returns the original clear‑text
        String decrypted = EncryptionUtilities.decrypt(key, encrypted);
        assertEquals("Decrypted value should match original clear text", clearText, decrypted);

        // Assert: decrypting with an incorrect key throws IllegalStateException
        try {
            EncryptionUtilities.decrypt("wrongKey", encrypted);
            fail("Expected IllegalStateException when decrypting with an incorrect key");
        } catch (IllegalStateException expected) {
            // expected exception
        }

        // Assert: decrypting a malformed hex string throws IllegalStateException
        try {
            EncryptionUtilities.decrypt(key, "ZZZZ");
            fail("Expected IllegalStateException when decrypting malformed hex string");
        } catch (IllegalStateException expected) {
            // expected exception
        }
    }
}
