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
        // A 16‑character key works for AES‑128 (the implementation expects a 16‑byte key)
        String key = "0123456789ABCDEF";

        // Plain text to encrypt and then decrypt
        String original = "The quick brown fox jumps over the lazy dog";

        // Use the companion encrypt method to obtain a valid hex string
        String encryptedHex = EncryptionUtilities.encrypt(key, original);

        // Decrypt and verify that we get the original text back
        String decrypted = EncryptionUtilities.decrypt(key, encryptedHex);
        assertEquals("Decrypted text should be identical to the original", original, decrypted);

        // Verify that an illegal hex string results in an IllegalStateException
        try {
            EncryptionUtilities.decrypt(key, "ZZZZ"); // not valid hex
            fail("Expected IllegalStateException for malformed hex input");
        } catch (IllegalStateException e) {
            // The cause should be the underlying exception from the decryption routine
            assertThat(e.getCause(), Matchers.instanceOf(Exception.class));
        }
    }
}
