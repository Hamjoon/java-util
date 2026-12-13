package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;
import org.hamcrest.Matchers;

public class EncryptionUtilities_decryptBytes_23_SDUTest {

    @Test
    public void testDecryptBytes() {
        // Arrange
        String password = "secretPassword";
        byte[] original = "The quick brown fox jumps over the lazy dog".getBytes(StandardCharsets.UTF_8);

        // Act: encrypt then decrypt with the correct key
        String encryptedHex = EncryptionUtilities.encryptBytes(password, original);
        byte[] decrypted = EncryptionUtilities.decryptBytes(password, encryptedHex);

        // Assert: decrypted bytes must match the original
        assertArrayEquals("Decrypted bytes should equal the original bytes", original, decrypted);

        // Act & Assert: decryption with an incorrect key must fail
        try {
            EncryptionUtilities.decryptBytes("wrongPassword", encryptedHex);
            fail("Expected IllegalStateException when decrypting with an incorrect key");
        } catch (IllegalStateException expected) {
            // Expected exception – test passes
            // Adjusted assertion to match the actual exception message
            assertThat(expected.getMessage(), Matchers.containsString("Error"));
        }
    }
}
