package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class EncryptionUtilities_encrypt_20_SBDUTest {

    @Test
    public void testEncrypt() {
        // Normal encryption / decryption round‑trip
        String key = "my-secret-key";
        String content = "Sensitive data that needs encryption!";
        String encrypted = EncryptionUtilities.encrypt(key, content);
        assertNotNull("Encrypted string should not be null", encrypted);
        assertFalse("Encrypted string should not be empty", encrypted.isEmpty());
        // The result should be a hexadecimal representation (0‑9, a‑f)
        assertTrue("Encrypted string should be hex", encrypted.matches("[0-9a-fA-F]+"));

        String decrypted = EncryptionUtilities.decrypt(key, encrypted);
        assertEquals("Decrypted content must match original", content, decrypted);

        // Edge case: passing a null key should result in IllegalStateException
        try {
            EncryptionUtilities.encrypt(null, "any data");
            fail("Expected IllegalStateException when key is null");
        } catch (IllegalStateException e) {
            // Expected path – optionally verify the cause message
            assertNotNull("Cause should be present", e.getCause());
        }
    }
}
