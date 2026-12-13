package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.nio.charset.StandardCharsets;

public class EncryptionUtilities_encryptBytes_21_SUTest {

    @Test
    public void testEncryptBytes() {
        // Arrange
        String key = "mySecretPassword";
        byte[] original = "The quick brown fox jumps over the lazy dog".getBytes(StandardCharsets.UTF_8);

        // Act – encrypt
        String encryptedHex = EncryptionUtilities.encryptBytes(key, original);

        // Assert – basic sanity checks
        assertNotNull("Encrypted hex should not be null", encryptedHex);
        assertFalse("Encrypted hex should not be empty", encryptedHex.isEmpty());

        // It should be a valid hex string (even length, only 0‑9 a‑f)
        assertThat("Encrypted string must be hex", encryptedHex, matchesPattern("(?i)^[0-9a-f]+$"));
        assertEquals("Hex string length must be even", 0, encryptedHex.length() % 2);

        // Act – decrypt with the same key
        byte[] decrypted = EncryptionUtilities.decryptBytes(key, encryptedHex);

        // Assert – round‑trip integrity
        assertArrayEquals("Decrypted bytes must equal the original", original, decrypted);

        // Act – encrypt with a different key
        String otherKey = "differentPassword";
        String encryptedHexOther = EncryptionUtilities.encryptBytes(otherKey, original);

        // Assert – different key yields different ciphertext
        assertNotEquals("Encryption with a different key should produce different output",
                encryptedHex, encryptedHexOther);
    }
}
