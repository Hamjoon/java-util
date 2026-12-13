package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

public class EncryptionUtilities_decryptBytes_23_SBDTest {

    @Test
    public void testDecryptBytes() {
        // Arrange – a known key and plaintext
        String key = "0123456789ABCDEF";               // 16‑character key for AES‑128
        byte[] original = "JUnit test payload".getBytes(StandardCharsets.UTF_8);

        // Act – encrypt then decrypt using the same key
        String encryptedHex = EncryptionUtilities.encryptBytes(key, original);
        byte[] decrypted = EncryptionUtilities.decryptBytes(key, encryptedHex);

        // Assert – the decrypted bytes must match the original payload
        assertArrayEquals("Decrypted bytes should equal the original", original, decrypted);

        // Act & Assert – using an incorrect key must result in an IllegalStateException
        try {
            EncryptionUtilities.decryptBytes("WRONGKEYWRONGKY", encryptedHex);
            fail("Expected IllegalStateException when decrypting with a wrong key");
        } catch (IllegalStateException expected) {
            // Expected exception – test passes
        }
    }
}
