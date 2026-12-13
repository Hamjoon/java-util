package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import com.cedarsoftware.util.ByteUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

public class EncryptionUtilities_encryptBytes_21_SBTest {

    @Test
    public void testEncryptBytes() {
        // Arrange – a valid key (16 characters = 128‑bit AES) and some content
        String key = "my-secret-key-123";               // 16‑char key
        byte[] content = "Hello World".getBytes(StandardCharsets.UTF_8);

        // Act – encrypt the same content twice
        String encrypted1 = EncryptionUtilities.encryptBytes(key, content);
        String encrypted2 = EncryptionUtilities.encryptBytes(key, content);

        // Assert – the result is non‑null, non‑empty and deterministic
        assertNotNull("Encryption result should not be null", encrypted1);
        assertFalse("Encryption result should not be empty", encrypted1.isEmpty());
        assertEquals("Encrypting the same data with the same key must be deterministic",
                     encrypted1, encrypted2);

        // The encrypted payload must differ from the original bytes
        byte[] decoded = ByteUtilities.decode(encrypted1);
        assertFalse("Decoded encrypted bytes must not equal the original content",
                    Arrays.equals(content, decoded));

        // Verify that a null key triggers the expected IllegalStateException
        try {
            EncryptionUtilities.encryptBytes(null, content);
            fail("Expected IllegalStateException when key is null");
        } catch (IllegalStateException e) {
            // Expected path – the cause should be a NullPointerException or similar
            assertNotNull("Exception should have a cause", e.getCause());
        }
    }
}
