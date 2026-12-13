package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link EncryptionUtilities#decrypt(String, String)}.
 */
public class EncryptionUtilities_decrypt_22_SBTest {

    @Test
    public void testDecrypt() {
        // ----- happy path ----------------------------------------------------
        // Use a deterministic key and plaintext.  The encrypt method (present in the same
        // utility class) is used to produce a valid ciphertext that can be fed back
        // into decrypt().
        String key = "MySuperSecretKey";          // 16‑character key (AES‑128)
        String plainText = "The quick brown fox jumps over the lazy dog";

        // The encrypt method returns a hex‑encoded string of the encrypted bytes.
        String encryptedHex = EncryptionUtilities.encrypt(key, plainText);
        assertNotNull("Encryption should produce a non‑null hex string", encryptedHex);
        assertFalse("Encryption should not return an empty string", encryptedHex.isEmpty());

        // Decrypt the previously encrypted value and verify we get the original text.
        String decrypted = EncryptionUtilities.decrypt(key, encryptedHex);
        assertEquals("Decrypted text must match the original plain text", plainText, decrypted);

        // ----- error handling ------------------------------------------------
        // Provide an invalid hex string – the underlying ByteUtilities.decode will throw
        // an exception which should be wrapped in an IllegalStateException by decrypt().
        String invalidHex = "ZZZ_not_a_hex_string";
        try {
            EncryptionUtilities.decrypt(key, invalidHex);
            fail("Expected IllegalStateException when decrypting an invalid hex string");
        } catch (IllegalStateException e) {
            // Verify the exception message and that a cause is present.
            assertThat(e.getMessage(), Matchers.containsString("Error occurred decrypting data"));
            assertNotNull("The IllegalStateException should wrap the original cause", e.getCause());
        }
    }
}
