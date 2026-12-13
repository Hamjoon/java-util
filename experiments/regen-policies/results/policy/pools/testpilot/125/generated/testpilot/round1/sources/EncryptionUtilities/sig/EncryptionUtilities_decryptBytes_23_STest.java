package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

/**
 * Tests the {@code EncryptionUtilities.decryptBytes(String, String)} method.
 * The test performs a round‑trip encryption/decryption using a known key and
 * verifies that the original byte array is recovered.
 */
public class EncryptionUtilities_decryptBytes_23_STest {

    @Test
    public void testDecryptBytes() {
        // Arrange: define a key and a clear‑text payload.
        String key = "MySuperSecretKey!";
        byte[] original = "The quick brown fox jumps over the lazy dog".getBytes(StandardCharsets.UTF_8);

        // Act: encrypt the payload to a hex string, then decrypt it back.
        String encryptedHex = EncryptionUtilities.encryptBytes(key, original);
        byte[] decrypted = EncryptionUtilities.decryptBytes(key, encryptedHex);

        // Assert: the decrypted bytes must be identical to the original payload.
        assertArrayEquals("Decrypted bytes should match the original input", original, decrypted);
    }
}
