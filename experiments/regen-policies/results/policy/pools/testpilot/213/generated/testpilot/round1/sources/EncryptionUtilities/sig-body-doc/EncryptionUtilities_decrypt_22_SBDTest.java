package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class EncryptionUtilities_decrypt_22_SBDTest {

    @Test
    public void testDecrypt() {
        // Arrange – a reproducible key and clear‑text
        String key = "0123456789ABCDEF";               // 16‑character key (AES‑128 compatible)
        String clearText = "The quick brown fox jumps over the lazy dog.";

        // Act – encrypt then decrypt
        String encryptedHex = EncryptionUtilities.encrypt(key, clearText);
        assertNotNull("Encryption should produce a non‑null hex string", encryptedHex);

        String decrypted = EncryptionUtilities.decrypt(key, encryptedHex);

        // Assert – the round‑trip yields the original text
        assertEquals("Decrypted text must match the original clear text", clearText, decrypted);

        // Additional scenario – malformed hex string should be wrapped in IllegalStateException
        try {
            EncryptionUtilities.decrypt(key, "ZZZZ");   // not a valid hex representation
            fail("Expected IllegalStateException when decrypting malformed hex data");
        } catch (IllegalStateException e) {
            // Verify that the exception message contains the expected hint
            assertThat(e.getMessage(), Matchers.containsString("Error occurred decrypting data"));
        }
    }
}
