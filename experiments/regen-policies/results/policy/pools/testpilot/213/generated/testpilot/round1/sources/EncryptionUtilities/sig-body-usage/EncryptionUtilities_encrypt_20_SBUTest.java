package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class EncryptionUtilities_encrypt_20_SBUTest {

    @Test
    public void testEncrypt() {
        // Normal encryption/decryption round‑trip
        String key = "testKey123";
        String content = "Sensitive data 123!";

        String encrypted = EncryptionUtilities.encrypt(key, content);
        assertNotNull("Encrypted string should not be null", encrypted);
        assertThat("Encrypted string should not be empty", encrypted, Matchers.not(Matchers.isEmptyOrNullString()));

        String decrypted = EncryptionUtilities.decrypt(key, encrypted);
        assertEquals("Decrypted content should match original", content, decrypted);

        // Verify that a null key results in an IllegalStateException (the method wraps any exception)
        try {
            EncryptionUtilities.encrypt(null, content);
            fail("Expected IllegalStateException when key is null");
        } catch (IllegalStateException expected) {
            // Expected path – test passes
        }
    }
}
