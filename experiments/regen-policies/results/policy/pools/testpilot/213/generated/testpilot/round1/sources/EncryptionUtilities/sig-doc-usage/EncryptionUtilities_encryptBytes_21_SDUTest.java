package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.nio.charset.StandardCharsets;

public class EncryptionUtilities_encryptBytes_21_SDUTest {

    @Test
    public void testEncryptBytes() {
        // Arrange
        String key = "mySecretPassword";
        byte[] original = "Hello, World!".getBytes(StandardCharsets.UTF_8);

        // Act
        String encryptedHex = EncryptionUtilities.encryptBytes(key, original);

        // Assert – encrypted output is non‑null, hex only, and even length
        assertNotNull("Encrypted string should not be null", encryptedHex);
        assertThat("Encrypted string should be hexadecimal", encryptedHex,
                Matchers.matchesPattern("^[0-9a-fA-F]+$"));
        assertEquals("Hex string length should be even", 0, encryptedHex.length() % 2);

        // Act – decrypt and verify round‑trip integrity
        byte[] decrypted = EncryptionUtilities.decryptBytes(key, encryptedHex);

        // Assert – original and decrypted byte arrays are identical
        assertArrayEquals("Decrypted bytes should match the original", original, decrypted);
    }
}
