package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link EncryptionUtilities#decryptBytes(String, String)}.
 */
public class EncryptionUtilities_decryptBytes_23_SBDTest {

    @Test
    public void testDecryptBytes() {
        // Arrange – a known key and plaintext
        String key = "1234567890ABCDEF";                     // 16‑byte key for AES‑128
        byte[] original = "The quick brown fox jumps over the lazy dog".getBytes(StandardCharsets.UTF_8);

        // Act – encrypt the plaintext to a hex string, then decrypt it back
        String encryptedHex = EncryptionUtilities.encryptBytes(key, original);
        byte[] decrypted = EncryptionUtilities.decryptBytes(key, encryptedHex);

        // Assert – the decrypted bytes must equal the original bytes
        assertArrayEquals("Decrypted bytes should match the original input", original, decrypted);

        // Additional check – passing an invalid hex string must result in IllegalStateException
        try {
            EncryptionUtilities.decryptBytes(key, "INVALID_HEX");
            fail("Expected IllegalStateException for malformed hex input");
        } catch (IllegalStateException e) {
            // Verify that the exception message contains the expected text
            assertThat(e.getMessage(), containsString("Error occurred decrypting data"));
        }
    }
}
