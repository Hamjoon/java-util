package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

public class EncryptionUtilities_decryptBytes_23_SBDUTest {

    @Test
    public void testDecryptBytes() {
        // Arrange: original data and a password
        byte[] original = "Test data 123!".getBytes(StandardCharsets.UTF_8);
        String password = "mySecretPassword";

        // Act: encrypt the data
        String encryptedHex = EncryptionUtilities.encryptBytes(password, original);

        // Assert: decrypt with the correct key returns the original bytes
        byte[] decrypted = EncryptionUtilities.decryptBytes(password, encryptedHex);
        assertArrayEquals("Decrypted bytes should match the original", original, decrypted);

        // Assert: decrypting with an incorrect key throws IllegalStateException
        try {
            EncryptionUtilities.decryptBytes("wrongPassword", encryptedHex);
            fail("Expected IllegalStateException when using an incorrect decryption key");
        } catch (IllegalStateException e) {
            // Expected exception
        }

        // Assert: decrypting a malformed hex string throws IllegalStateException
        try {
            EncryptionUtilities.decryptBytes(password, "not-a-hex-string");
            fail("Expected IllegalStateException when decrypting malformed hex string");
        } catch (IllegalStateException e) {
            // Expected exception
        }
    }
}
