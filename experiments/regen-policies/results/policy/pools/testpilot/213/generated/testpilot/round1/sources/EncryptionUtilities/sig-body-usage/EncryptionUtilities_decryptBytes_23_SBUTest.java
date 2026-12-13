package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

public class EncryptionUtilities_decryptBytes_23_SBUTest {

    @Test
    public void testDecryptBytes() {
        // Arrange: original data and a password
        byte[] originalBytes = "Hello World!".getBytes(StandardCharsets.UTF_8);
        String password = "mySecretPassword";

        // Act: encrypt the bytes to a hex string
        String encryptedHex = EncryptionUtilities.encryptBytes(password, originalBytes);
        assertNotNull("Encrypted hex string should not be null", encryptedHex);
        assertFalse("Encrypted hex string should not be empty", encryptedHex.isEmpty());

        // Decrypt with the correct password and verify the result matches the original
        byte[] decryptedBytes = EncryptionUtilities.decryptBytes(password, encryptedHex);
        assertArrayEquals("Decrypted bytes should equal the original bytes", originalBytes, decryptedBytes);

        // Decrypt with an incorrect password – should throw IllegalStateException
        try {
            EncryptionUtilities.decryptBytes("wrongPassword", encryptedHex);
            fail("Expected IllegalStateException when decrypting with an incorrect password");
        } catch (IllegalStateException e) {
            // Expected exception
            assertNotNull(e.getCause());
        }

        // Decrypt with malformed hex – should also throw IllegalStateException
        try {
            EncryptionUtilities.decryptBytes(password, "ZZZZ");
            fail("Expected IllegalStateException when decrypting malformed hex string");
        } catch (IllegalStateException e) {
            // Expected exception
            assertNotNull(e.getCause());
        }
    }
}
