package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

public class EncryptionUtilities_decryptBytes_23_SDUTest {

    @Test
    public void testDecryptBytes() {
        // Arrange: original data and a password
        byte[] original = "Test data 123!".getBytes(StandardCharsets.UTF_8);
        String password = "mySecret";

        // Act: encrypt then decrypt with the correct password
        String encryptedHex = EncryptionUtilities.encryptBytes(password, original);
        assertNotNull("Encryption should produce a non‑null hex string", encryptedHex);
        byte[] decrypted = EncryptionUtilities.decryptBytes(password, encryptedHex);

        // Assert: decrypted bytes match the original
        assertArrayEquals("Decrypted bytes must equal the original", original, decrypted);

        // Act & Assert: using a wrong password must throw IllegalStateException
        try {
            EncryptionUtilities.decryptBytes("wrongPassword", encryptedHex);
            fail("Expected IllegalStateException when decrypting with an incorrect key");
        } catch (IllegalStateException expected) {
            // Expected exception – test passes
        }
    }
}
