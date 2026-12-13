package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link EncryptionUtilities#decryptBytes(String, String)}.
 */
public class EncryptionUtilities_decryptBytes_23_STest {

    @Test
    public void testDecryptBytes() {
        // Arrange
        String key = "testKey123";
        byte[] original = "Hello World".getBytes(StandardCharsets.UTF_8);

        // Act – encrypt first so we have a valid hex string, then decrypt it.
        String encryptedHex = EncryptionUtilities.encryptBytes(key, original);
        byte[] decrypted = EncryptionUtilities.decryptBytes(key, encryptedHex);

        // Assert – the decrypted bytes must match the original input.
        assertArrayEquals("Decrypted bytes should be identical to the original data", original, decrypted);
    }
}
