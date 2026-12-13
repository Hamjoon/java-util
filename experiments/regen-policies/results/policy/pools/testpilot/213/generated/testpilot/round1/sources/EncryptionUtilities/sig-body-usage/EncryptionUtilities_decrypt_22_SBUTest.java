package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class EncryptionUtilities_decrypt_22_SBUTest {

    @Test
    public void testDecrypt() {
        // Arrange
        String key = "mySecretKey";
        String original = "Sensitive data 123!";

        // Act – encrypt then decrypt
        String encrypted = EncryptionUtilities.encrypt(key, original);
        assertNotNull("Encryption should produce a non‑null string", encrypted);
        String decrypted = EncryptionUtilities.decrypt(key, encrypted);

        // Assert – round‑trip yields the original text
        assertEquals("Decrypted text must match the original", original, decrypted);

        // Additional check – malformed hex string should result in IllegalStateException
        try {
            EncryptionUtilities.decrypt(key, "notAHexString");
            fail("Expected IllegalStateException when decrypting malformed hex input");
        } catch (IllegalStateException e) {
            // Verify that the exception message contains the expected text
            assertThat(e.getMessage(), Matchers.containsString("Error occurred decrypting data"));
        }
    }
}
