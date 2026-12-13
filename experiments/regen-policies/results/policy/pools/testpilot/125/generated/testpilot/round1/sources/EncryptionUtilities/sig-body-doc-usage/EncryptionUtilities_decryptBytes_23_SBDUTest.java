package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

public class EncryptionUtilities_decryptBytes_23_SBDUTest {

    @Test
    public void testDecryptBytes() {
        // Arrange: original data and a password
        byte[] original = "Hello World!".getBytes(StandardCharsets.UTF_8);
        String password = "mySecretPassword";

        // Act: encrypt then decrypt with the correct password
        String encryptedHex = EncryptionUtilities.encryptBytes(password, original);
        byte[] decrypted = EncryptionUtilities.decryptBytes(password, encryptedHex);

        // Assert: decrypted data matches the original
        assertArrayEquals("Decrypted bytes should equal the original bytes", original, decrypted);

        // ---- Negative scenarios ----

        // Wrong password should cause an IllegalStateException
        try {
            EncryptionUtilities.decryptBytes("wrongPassword", encryptedHex);
            fail("Expected IllegalStateException when decrypting with an incorrect key");
        } catch (IllegalStateException e) {
            // Expected exception
        }

        // Invalid hex string should also cause an IllegalStateException
        try {
            EncryptionUtilities.decryptBytes(password, "ZZZZ");
            fail("Expected IllegalStateException when decrypting an invalid hex string");
        } catch (IllegalStateException e) {
            // Expected exception
        }
    }
}
