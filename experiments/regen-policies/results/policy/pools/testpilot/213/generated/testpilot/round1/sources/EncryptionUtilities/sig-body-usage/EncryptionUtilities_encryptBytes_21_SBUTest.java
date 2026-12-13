package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

public class EncryptionUtilities_encryptBytes_21_SBUTest {

    @Test
    public void testEncryptBytes() {
        // Arrange
        String key = "mySecretPassword";
        byte[] original = "Hello World!".getBytes(StandardCharsets.UTF_8);

        // Act
        String encryptedHex = EncryptionUtilities.encryptBytes(key, original);

        // Assert – basic sanity checks
        assertNotNull("Encrypted string should not be null", encryptedHex);
        assertFalse("Encrypted string should not be empty", encryptedHex.isEmpty());

        // Decrypt and verify round‑trip integrity
        byte[] decrypted = EncryptionUtilities.decryptBytes(key, encryptedHex);
        assertArrayEquals("Decrypted bytes must match the original", original, decrypted);

        // A different key must produce a different ciphertext
        String encryptedHexWithOtherKey = EncryptionUtilities.encryptBytes("differentKey", original);
        assertNotEquals("Ciphertext should differ when a different key is used",
                encryptedHex, encryptedHexWithOtherKey);
    }
}
