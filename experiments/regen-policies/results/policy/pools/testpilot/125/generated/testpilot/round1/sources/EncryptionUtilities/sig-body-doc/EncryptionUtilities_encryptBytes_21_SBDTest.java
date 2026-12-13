package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import com.cedarsoftware.util.ByteUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link EncryptionUtilities#encryptBytes(String, byte[])}.
 */
public class EncryptionUtilities_encryptBytes_21_SBDTest {

    @Test
    public void testEncryptBytes() {
        // ----- happy path ----------------------------------------------------
        String key = "mySecretKey12345";                     // 16‑char key → 128‑bit AES key
        byte[] content = "The quick brown fox".getBytes(StandardCharsets.UTF_8);

        // first encryption
        String encrypted1 = EncryptionUtilities.encryptBytes(key, content);
        assertNotNull("Encryption result must not be null", encrypted1);
        assertFalse("Encryption result must not be empty", encrypted1.isEmpty());

        // result must be a valid hexadecimal string (even number of hex digits)
        assertTrue("Result must be hex", encrypted1.matches("^[0-9a-fA-F]+$"));
        assertEquals("Hex string length must be even", 0, encrypted1.length() % 2);

        // second encryption with the same inputs must yield the same output
        String encrypted2 = EncryptionUtilities.encryptBytes(key, content);
        assertEquals("Encryption must be deterministic for same key/content", encrypted1, encrypted2);

        // ----- error handling ------------------------------------------------
        try {
            EncryptionUtilities.encryptBytes(null, content);
            fail("Calling encryptBytes with a null key should throw IllegalStateException");
        } catch (IllegalStateException e) {
            // expected – the underlying cipher creation fails and is wrapped
            assertNotNull("Cause of IllegalStateException should be present", e.getCause());
        }

        try {
            EncryptionUtilities.encryptBytes(key, null);
            fail("Calling encryptBytes with a null content array should throw IllegalStateException");
        } catch (IllegalStateException e) {
            // expected – the underlying cipher.doFinal throws NPE which is wrapped
            assertNotNull("Cause of IllegalStateException should be present", e.getCause());
        }
    }
}
