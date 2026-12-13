package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link EncryptionUtilities#encryptBytes(String, byte[])}.
 */
public class EncryptionUtilities_encryptBytes_21_SBTest {

    @Test
    public void testEncryptBytes() {
        // Arrange – a deterministic key (16‑byte length works for AES‑128) and a simple payload.
        String key = "0123456789ABCDEF";               // 16 characters → 16 bytes
        byte[] original = "Hello World!".getBytes();   // payload to encrypt

        // Keep a copy of the original array to verify it is not mutated by the method.
        byte[] copyBefore = original.clone();

        // Act – encrypt the payload.
        String encrypted = EncryptionUtilities.encryptBytes(key, original);

        // Assert – the result is a non‑null, non‑empty Base64‑like string.
        assertNotNull("Encrypted string should not be null", encrypted);
        assertFalse("Encrypted string should not be empty", encrypted.isEmpty());
        // Base64 strings consist of A‑Z, a‑z, 0‑9, '+', '/', and optional padding '='.
        assertThat("Encrypted string should be Base64 encoded",
                encrypted, Matchers.matchesPattern("^[A-Za-z0-9+/]+={0,2}$"));

        // Assert – the input array has not been altered.
        assertArrayEquals("Input byte array must remain unchanged", copyBefore, original);
    }
}
