package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link EncryptionUtilities#encryptBytes(String, byte[])}.
 */
public class EncryptionUtilities_encryptBytes_21_SDTest {

    @Test
    public void testEncryptBytes() {
        // Arrange
        String key = "mySecretKey12345";               // 16‑character key for AES‑128
        byte[] content = "Hello World".getBytes(StandardCharsets.UTF_8);

        // Act
        String encrypted = EncryptionUtilities.encryptBytes(key, content);
        String encryptedAgain = EncryptionUtilities.encryptBytes(key, content);

        // Assert – basic contract
        assertNotNull("Encrypted string should not be null", encrypted);
        assertThat("Encrypted string should be hexadecimal", encrypted,
                Matchers.matchesPattern("^[0-9a-fA-F]+$"));
        assertEquals("Hex string length should be even", 0, encrypted.length() % 2);

        // Assert – deterministic output (same key & content yields same ciphertext)
        assertEquals("Encrypting the same data with the same key should be deterministic",
                encrypted, encryptedAgain);
    }
}
