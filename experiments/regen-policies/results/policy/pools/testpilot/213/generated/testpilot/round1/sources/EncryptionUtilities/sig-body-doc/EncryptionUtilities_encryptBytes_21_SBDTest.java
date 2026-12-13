package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import com.cedarsoftware.util.ByteUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.nio.charset.StandardCharsets;

public class EncryptionUtilities_encryptBytes_21_SBDTest {

    @Test
    public void testEncryptBytes() {
        // Arrange – a 16‑character key (AES‑128) and some sample content
        String key1 = "mySecretKey12345";          // 16 chars → 128‑bit key
        String key2 = "anotherSecretKey";          // different key
        byte[] content = "The quick brown fox".getBytes(StandardCharsets.UTF_8);

        // Act – encrypt with the first key
        String encrypted1 = EncryptionUtilities.encryptBytes(key1, content);

        // Assert – basic sanity checks
        assertNotNull("Encrypted string must not be null", encrypted1);
        assertFalse("Encrypted string must not be empty", encrypted1.isEmpty());
        assertThat("Encrypted string must be hexadecimal", encrypted1,
                Matchers.matchesPattern("^[0-9a-fA-F]+$"));

        // Act – encrypt the same data again with the same key (deterministic)
        String encrypted1Again = EncryptionUtilities.encryptBytes(key1, content);
        assertEquals("Encryption must be deterministic for same key/content", encrypted1, encrypted1Again);

        // Act – encrypt with a different key
        String encrypted2 = EncryptionUtilities.encryptBytes(key2, content);
        assertNotEquals("Different keys should produce different ciphertexts", encrypted1, encrypted2);

        // Decode the hex back to bytes and verify block‑size alignment (AES block = 16 bytes)
        byte[] decoded = ByteUtilities.decode(encrypted1);
        assertNotNull("Decoded byte array must not be null", decoded);
        assertTrue("Decoded length should be a multiple of AES block size (16)", decoded.length % 16 == 0);

        // Verify that a null key results in an IllegalStateException
        try {
            EncryptionUtilities.encryptBytes(null, content);
            fail("Expected IllegalStateException when key is null");
        } catch (IllegalStateException expected) {
            // Expected path – test passes
        }
    }
}
