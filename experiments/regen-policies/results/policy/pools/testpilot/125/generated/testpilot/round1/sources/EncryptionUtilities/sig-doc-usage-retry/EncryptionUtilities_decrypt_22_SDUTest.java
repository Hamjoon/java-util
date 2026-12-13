package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class EncryptionUtilities_decrypt_22_SDUTest {

    @Test
    public void testDecrypt() {
        // Normal encryption/decryption round‑trip
        String key = "mySecretKey";
        String original = "Sensitive data 123!@#";

        // encrypt the original text
        String encrypted = EncryptionUtilities.encrypt(key, original);
        assertNotNull("Encrypted string should not be null", encrypted);
        assertNotEquals("Encrypted string should differ from original", original, encrypted);

        // decrypt and verify we get the original back
        String decrypted = EncryptionUtilities.decrypt(key, encrypted);
        assertEquals("Decrypted text should match the original", original, decrypted);

        // Verify that a malformed hex string causes an exception (type may vary)
        String malformedHex = "ZZZZ"; // not a valid hex representation
        try {
            EncryptionUtilities.decrypt(key, malformedHex);
            fail("Expected an exception for malformed hex input");
        } catch (Exception e) {
            // The exact exception type depends on the implementation.
            // Accept IllegalStateException, IllegalArgumentException, or any RuntimeException.
            assertTrue("Unexpected exception type: " + e.getClass(),
                    e instanceof IllegalStateException ||
                    e instanceof IllegalArgumentException ||
                    e instanceof RuntimeException);
        }
    }
}
