package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link EncryptionUtilities#decryptBytes(String, String)}.
 */
public class EncryptionUtilities_decryptBytes_23_SBDTest {

    @Test
    public void testDecryptBytes() {
        // Arrange
        String key = "mySecretKey12345";                     // any non‑null key
        byte[] original = "Hello World".getBytes(StandardCharsets.UTF_8);

        // Act – encrypt then decrypt with the same key
        String encryptedHex = EncryptionUtilities.encryptBytes(key, original);
        byte[] decrypted = EncryptionUtilities.decryptBytes(key, encryptedHex);

        // Assert – the decrypted bytes must match the original bytes
        assertArrayEquals("Decrypted bytes should equal the original bytes", original, decrypted);

        // Act – attempt decryption with a wrong key and verify that an IllegalStateException is thrown
        String wrongKey = "wrongSecretKey6789";
        try {
            EncryptionUtilities.decryptBytes(wrongKey, encryptedHex);
            fail("Expected IllegalStateException when decrypting with an incorrect key");
        } catch (IllegalStateException e) {
            // Expected path – the cause should be a cryptographic exception
            assertNotNull("Exception should have a cause", e.getCause());
        }
    }
}
