package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link EncryptionUtilities#decryptBytes(String, String)}.
 */
public class EncryptionUtilities_decryptBytes_23_SDTest {

    @Test
    public void testDecryptBytes() {
        // Arrange
        String key = "mySecretKey";
        byte[] original = "Hello, World!".getBytes(StandardCharsets.UTF_8);

        // Act – encrypt then decrypt with the correct key
        String encryptedHex = EncryptionUtilities.encryptBytes(key, original);
        byte[] decrypted = EncryptionUtilities.decryptBytes(key, encryptedHex);

        // Assert – the decrypted bytes must match the original
        assertArrayEquals("Decrypted bytes should equal the original data", original, decrypted);

        // Act & Assert – decrypting with an incorrect key must fail
        try {
            EncryptionUtilities.decryptBytes("wrongKey", encryptedHex);
            fail("Expected IllegalStateException when decrypting with an incorrect key");
        } catch (IllegalStateException expected) {
            // Expected exception – test passes
        }
    }
}
