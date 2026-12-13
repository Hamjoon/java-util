package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.matchesPattern;
import java.nio.charset.StandardCharsets;

public class EncryptionUtilities_encryptBytes_21_SDUTest {

    @Test
    public void testEncryptBytes() {
        // Arrange
        String key = "mySecretPassword";
        String otherKey = "otherPassword";
        byte[] original = "Hello World!".getBytes(StandardCharsets.UTF_8);

        // Act
        String encryptedHex = EncryptionUtilities.encryptBytes(key, original);
        String encryptedHexAgain = EncryptionUtilities.encryptBytes(key, original);
        String encryptedHexOtherKey = EncryptionUtilities.encryptBytes(otherKey, original);
        byte[] decrypted = EncryptionUtilities.decryptBytes(key, encryptedHex);

        // Assert: result is non‑null and looks like hex
        assertNotNull("Encrypted hex string should not be null", encryptedHex);
        assertThat("Encrypted hex should be a hexadecimal string",
                encryptedHex, matchesPattern("^[0-9a-fA-F]+$"));

        // Assert: round‑trip decryption yields the original bytes
        assertArrayEquals("Decrypted bytes must match the original", original, decrypted);

        // Assert: encryption is deterministic for the same key/content
        assertEquals("Encrypting the same data with the same key must produce identical output",
                encryptedHex, encryptedHexAgain);

        // Assert: different key produces different ciphertext
        assertNotEquals("Different keys should produce different ciphertexts",
                encryptedHex, encryptedHexOtherKey);
    }
}
