package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link EncryptionUtilities#decryptBytes(String, String)}.
 */
public class EncryptionUtilities_decryptBytes_23_SBTest {

    @Test
    public void testDecryptBytes() {
        // Arrange: a reproducible key and clear‑text payload
        String key = "0123456789ABCDEF";                     // 16‑character key (128‑bit AES)
        byte[] clearText = "The quick brown fox".getBytes(StandardCharsets.UTF_8);

        // Act: encrypt the payload using the same utility class, then decrypt it
        String encryptedHex = EncryptionUtilities.encryptBytes(key, clearText);
        byte[] decrypted = EncryptionUtilities.decryptBytes(key, encryptedHex);

        // Assert: the decrypted bytes must match the original clear‑text bytes
        assertArrayEquals("Decrypted bytes should equal the original clear‑text", clearText, decrypted);
    }
}
