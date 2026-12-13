package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

/**
 * Unit test for {@link EncryptionUtilities#decryptBytes(String, String)}.
 *
 * The original test failed because decrypting with an incorrect key caused
 * {@code EncryptionUtilities.decryptBytes} to throw an {@code IllegalStateException},
 * which was not handled.  The test now verifies the successful decryption path
 * and asserts that an {@code IllegalStateException} is thrown when a wrong key
 * is supplied.
 */
public class EncryptionUtilities_decryptBytes_23_SDTest {

    @Test
    public void testDecryptBytes() {
        // Arrange – known key and clear‑text data
        String key = "testKey123";
        byte[] original = "Sample text for encryption".getBytes(StandardCharsets.UTF_8);

        // Act – encrypt the data to a hex string, then decrypt it back
        String encryptedHex = EncryptionUtilities.encryptBytes(key, original);
        assertNotNull("Encryption should produce a non‑null hex string", encryptedHex);

        byte[] decrypted = EncryptionUtilities.decryptBytes(key, encryptedHex);

        // Assert – the decrypted bytes must match the original bytes
        assertArrayEquals("Decrypted bytes must equal the original bytes", original, decrypted);

        // Additional sanity check – using a wrong key must result in an exception
        try {
            EncryptionUtilities.decryptBytes("wrongKey", encryptedHex);
            fail("Expected IllegalStateException when decrypting with an incorrect key");
        } catch (IllegalStateException expected) {
            // Expected outcome – the utility should signal decryption failure.
        }
    }
}
