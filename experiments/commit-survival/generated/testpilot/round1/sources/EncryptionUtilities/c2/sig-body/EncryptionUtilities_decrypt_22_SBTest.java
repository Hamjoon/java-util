package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class EncryptionUtilities_decrypt_22_SBTest {

    @Test
    public void testDecrypt() {
        // Arrange – a 16‑byte AES key and a known plaintext
        String key = "1234567890abcdef";          // 16 characters = 128‑bit key
        String plaintext = "TestMessage123";

        // Act – encrypt the plaintext using the same utility (assumes encrypt is public)
        String encryptedHex = EncryptionUtilities.encrypt(key, plaintext);

        // Assert – decrypt with the correct key returns the original plaintext
        String decrypted = EncryptionUtilities.decrypt(key, encryptedHex);
        assertEquals("Decrypted text should match original plaintext", plaintext, decrypted);

        // Assert – decrypting with an incorrect key throws IllegalStateException
        String wrongKey = "fedcba0987654321";
        try {
            EncryptionUtilities.decrypt(wrongKey, encryptedHex);
            fail("Expected IllegalStateException when decrypting with an incorrect key");
        } catch (IllegalStateException e) {
            // Verify the exception message contains the expected text
            assertThat(e.getMessage(), Matchers.containsString("Error occurred decrypting data"));
        }
    }
}
