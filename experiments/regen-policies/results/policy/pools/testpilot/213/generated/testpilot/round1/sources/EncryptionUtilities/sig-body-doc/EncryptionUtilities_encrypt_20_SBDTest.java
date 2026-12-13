package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class EncryptionUtilities_encrypt_20_SBDTest {

    @Test
    public void testEncrypt() {
        // Arrange – a 16‑character key (128‑bit) and a simple payload
        String key = "0123456789abcdef";
        String content = "Hello World";

        // Act – encrypt the content
        String encrypted = EncryptionUtilities.encrypt(key, content);

        // Assert – the result is a non‑null, even‑length hexadecimal string
        assertNotNull("Encrypted value should not be null", encrypted);
        assertTrue("Encrypted value should be hexadecimal", encrypted.matches("[0-9a-fA-F]+"));
        assertEquals("Hex string should have an even length", 0, encrypted.length() % 2);

        // The encryption should be deterministic for the same key/content pair
        String encryptedAgain = EncryptionUtilities.encrypt(key, content);
        assertEquals("Encrypting the same data with the same key should yield the same result",
                     encrypted, encryptedAgain);

        // Verify that a null key results in an IllegalStateException
        try {
            EncryptionUtilities.encrypt(null, content);
            fail("Expected IllegalStateException when key is null");
        } catch (IllegalStateException expected) {
            // Expected exception – test passes
        }
    }
}
