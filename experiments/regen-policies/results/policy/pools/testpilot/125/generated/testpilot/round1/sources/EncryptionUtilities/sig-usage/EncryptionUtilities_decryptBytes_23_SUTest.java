package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class EncryptionUtilities_decryptBytes_23_SUTest {

    @Test
    public void testDecryptBytes() {
        // Arrange: create a sample byte array and a password
        byte[] originalBytes = new byte[] {0, 1, 2, 3, 4, 5, -1, 127};
        String password = "mySecretPassword";

        // Act: encrypt the bytes to a hex string, then decrypt back
        String encryptedHex = EncryptionUtilities.encryptBytes(password, originalBytes);
        assertNotNull("Encrypted hex string should not be null", encryptedHex);
        assertFalse("Encrypted hex string should not be empty", encryptedHex.isEmpty());

        byte[] decryptedBytes = EncryptionUtilities.decryptBytes(password, encryptedHex);

        // Assert: the decrypted bytes must equal the original bytes
        assertArrayEquals("Decrypted bytes must match the original bytes", originalBytes, decryptedBytes);

        // Additional check: using a wrong password should not succeed (expect an exception)
        try {
            EncryptionUtilities.decryptBytes("wrongPassword", encryptedHex);
            fail("Decrypting with an incorrect password should throw an exception");
        } catch (Exception ignored) {
            // Expected path – any exception indicates the decryption failed as intended
        }
    }
}
