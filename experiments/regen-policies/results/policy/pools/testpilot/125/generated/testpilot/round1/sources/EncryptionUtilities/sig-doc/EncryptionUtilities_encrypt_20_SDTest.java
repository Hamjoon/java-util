package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class EncryptionUtilities_encrypt_20_SDTest {

    @Test
    public void testEncrypt() {
        // A 16‑character key for AES‑128 (128‑bit key)
        String key = "0123456789ABCDEF";
        String content = "The quick brown fox jumps over the lazy dog";

        // First encryption
        String encrypted1 = EncryptionUtilities.encrypt(key, content);
        assertNotNull("Encrypted result should not be null", encrypted1);
        assertFalse("Encrypted result should not be empty", encrypted1.isEmpty());

        // Verify that the result is a hexadecimal string
        assertThat("Encrypted result should be hex", encrypted1, matchesPattern("^[0-9a-fA-F]+$"));
        assertEquals("Hex string length should be even", 0, encrypted1.length() % 2);

        // Deterministic: same inputs produce the same output
        String encrypted2 = EncryptionUtilities.encrypt(key, content);
        assertEquals("Encrypting the same content with the same key should be deterministic",
                     encrypted1, encrypted2);

        // Different content should yield a different ciphertext
        String encrypted3 = EncryptionUtilities.encrypt(key, content + "!");
        assertNotEquals("Different content should produce a different ciphertext",
                        encrypted1, encrypted3);
    }
}
