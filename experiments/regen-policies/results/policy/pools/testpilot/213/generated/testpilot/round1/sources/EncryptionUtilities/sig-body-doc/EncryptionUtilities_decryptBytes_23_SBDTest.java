package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import com.cedarsoftware.util.ByteUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link EncryptionUtilities#decryptBytes(String, String)}.
 */
public class EncryptionUtilities_decryptBytes_23_SBDTest {

    @Test
    public void testDecryptBytes() {
        // Arrange – a reproducible key and plaintext
        String key = "0123456789ABCDEF"; // 16‑character key (AES‑128)
        byte[] original = "Sample text for encryption".getBytes(StandardCharsets.UTF_8);

        // Act – encrypt the data using the same utility, then decode the hex string
        byte[] encrypted = EncryptionUtilities.encryptBytes(key, original);
        String hex = ByteUtilities.encode(encrypted);
        byte[] decrypted = EncryptionUtilities.decryptBytes(key, hex);

        // Assert – the round‑trip yields the original bytes
        assertArrayEquals("Decrypted bytes should match the original", original, decrypted);

        // Additional check – an invalid hex string must cause an IllegalStateException
        try {
            EncryptionUtilities.decryptBytes(key, "invalidhex");
            fail("Expected IllegalStateException when decrypting malformed hex string");
        } catch (IllegalStateException e) {
            // Verify the exception message contains the expected text
            assertThat(e.getMessage(), Matchers.containsString("Error occurred decrypting data"));
        }
    }
}
