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
        byte[] originalBytes = "Hello World".getBytes(StandardCharsets.UTF_8);

        // Act
        String encryptedHex = EncryptionUtilities.encryptBytes(key, originalBytes);

        // Assert – basic sanity checks
        assertNotNull("Encrypted hex string should not be null", encryptedHex);
        assertFalse("Encrypted hex string should not be empty", encryptedHex.isEmpty());
        assertTrue("Encrypted hex should contain only hex characters",
                encryptedHex.matches("[0-9A-Fa-f]+"));

        // Round‑trip decryption should yield the original bytes
        byte[] decryptedBytes = EncryptionUtilities.decryptBytes(key, encryptedHex);
        assertArrayEquals("Decrypted bytes must match the original", originalBytes, decryptedBytes);

        // Using a different key must produce a different ciphertext
        String otherKey = "differentPassword";
        String encryptedHexWithOtherKey = EncryptionUtilities.encryptBytes(otherKey, originalBytes);
        assertNotEquals("Ciphertext with a different key should differ",
                encryptedHex, encryptedHexWithOtherKey);
    }
}
