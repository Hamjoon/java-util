package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class EncryptionUtilities_decryptBytes_23_SDTest {

    @Test
    public void testDecryptBytes() {
        // Arrange: a known key and some clear‑text data
        String key = "TestEncryptionKey123!";
        byte[] original = "The quick brown fox jumps over the lazy dog".getBytes();

        // Act: encrypt the data to a hex string, then decrypt it back
        String encryptedHex = EncryptionUtilities.encryptBytes(key, original);
        byte[] decrypted = EncryptionUtilities.decryptBytes(key, encryptedHex);

        // Assert: the decrypted bytes must be identical to the original bytes
        assertArrayEquals("Decrypted bytes should match the original input", original, decrypted);
    }
}
