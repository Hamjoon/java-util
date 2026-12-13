package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

public class EncryptionUtilities_decryptBytes_23_SBTest {

    @Test
    public void testDecryptBytes() {
        // Arrange – a known key and plaintext
        String key = "MySecretKey12345";                     // 16‑character key (AES‑128)
        byte[] original = "The quick brown fox".getBytes(StandardCharsets.UTF_8);

        // Act – encrypt the plaintext using the companion method and then decrypt it
        String encryptedHex = EncryptionUtilities.encryptBytes(key, original);
        byte[] decrypted = EncryptionUtilities.decryptBytes(key, encryptedHex);

        // Assert – the decrypted bytes must match the original plaintext
        assertArrayEquals("Decrypted bytes should equal the original plaintext", original, decrypted);

        // -----------------------------------------------------------------
        // Additional negative test in the same method (required: exactly one @Test)
        // -----------------------------------------------------------------
        // An invalid hex string should cause an IllegalStateException
        String badHex = "ZZZZ"; // not a valid hex representation
        try {
            EncryptionUtilities.decryptBytes(key, badHex);
            fail("Expected IllegalStateException for malformed hex input");
        } catch (IllegalStateException e) {
            // Expected path – verify the cause is a decoding problem
            assertNotNull("Exception should have a cause", e.getCause());
        }
    }
}
