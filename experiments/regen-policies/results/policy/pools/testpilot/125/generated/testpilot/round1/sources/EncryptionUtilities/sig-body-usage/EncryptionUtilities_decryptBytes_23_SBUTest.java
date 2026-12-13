package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class EncryptionUtilities_decryptBytes_23_SBUTest {

    @Test
    public void testDecryptBytes() {
        // Arrange
        String password = "mySecretPassword";
        byte[] originalBytes = new byte[] { 0, 1, 2, 3, 4, 5, (byte) 255, 127, -128 };

        // Act – encrypt then decrypt with the correct password
        String encryptedHex = EncryptionUtilities.encryptBytes(password, originalBytes);
        assertNotNull("Encrypted hex string should not be null", encryptedHex);
        byte[] decryptedBytes = EncryptionUtilities.decryptBytes(password, encryptedHex);

        // Assert – the decrypted bytes must match the original
        assertArrayEquals("Decrypted bytes should equal the original bytes", originalBytes, decryptedBytes);

        // Act & Assert – using an incorrect password must result in IllegalStateException
        try {
            EncryptionUtilities.decryptBytes("incorrectPassword", encryptedHex);
            fail("Expected IllegalStateException when decrypting with a wrong password");
        } catch (IllegalStateException e) {
            // Expected exception – optionally verify the cause type
            assertNotNull("Cause of IllegalStateException should not be null", e.getCause());
        }
    }
}
