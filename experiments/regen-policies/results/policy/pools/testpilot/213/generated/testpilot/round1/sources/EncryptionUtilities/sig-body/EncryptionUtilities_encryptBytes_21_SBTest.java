package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link EncryptionUtilities#encryptBytes(String, byte[])}.
 */
public class EncryptionUtilities_encryptBytes_21_SBTest {

    @Test
    public void testEncryptBytes() {
        // ----- Normal operation -------------------------------------------------
        String key = "mySecretKey12345";               // 16‑character key → 128‑bit AES key
        byte[] content = "Hello World".getBytes(StandardCharsets.UTF_8);

        // The method should return a non‑null, non‑empty Base64‑encoded string.
        String encrypted = EncryptionUtilities.encryptBytes(key, content);
        assertNotNull("Encrypted string must not be null", encrypted);
        assertFalse("Encrypted string must not be empty", encrypted.isEmpty());

        // ----- Error handling ----------------------------------------------------
        // Supplying a null key should cause the underlying cipher creation to fail,
        // which the method wraps in an IllegalStateException.
        try {
            EncryptionUtilities.encryptBytes(null, content);
            fail("Expected IllegalStateException when key is null");
        } catch (IllegalStateException e) {
            // Verify that the exception message contains the expected text.
            assertThat(e.getMessage(), Matchers.containsString("Error occurred encrypting data"));
        }
    }
}
