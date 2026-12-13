package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

public class EncryptionUtilities_encryptBytes_21_SBDUTest {

    @Test
    public void testEncryptBytes() {
        // Arrange
        String key = "password123";
        byte[] original = "Sample text for encryption".getBytes(StandardCharsets.UTF_8);

        // Act – encrypt
        String encryptedHex = EncryptionUtilities.encryptBytes(key, original);

        // Assert – encryption result is non‑null and non‑empty
        assertNotNull("Encrypted hex string should not be null", encryptedHex);
        assertFalse("Encrypted hex string should not be empty", encryptedHex.isEmpty());

        // Act – decrypt
        byte[] decrypted = EncryptionUtilities.decryptBytes(key, encryptedHex);

        // Assert – round‑trip yields the original bytes
        assertArrayEquals("Decrypted bytes should match the original", original, decrypted);

        // Verify that a null key triggers the expected IllegalStateException
        try {
            EncryptionUtilities.encryptBytes(null, original);
            fail("Expected IllegalStateException when key is null");
        } catch (IllegalStateException expected) {
            // Expected path – test passes
        }
    }
}
