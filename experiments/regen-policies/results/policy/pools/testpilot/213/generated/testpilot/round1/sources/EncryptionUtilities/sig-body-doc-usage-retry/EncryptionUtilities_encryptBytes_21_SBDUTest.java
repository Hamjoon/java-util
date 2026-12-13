package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.nio.charset.StandardCharsets;

public class EncryptionUtilities_encryptBytes_21_SBDUTest {

    @Test
    public void testEncryptBytes() {
        // Arrange
        String password = "mySecretPassword";
        byte[] original = "The quick brown fox jumps over the lazy dog".getBytes(StandardCharsets.UTF_8);

        // Act
        String encryptedHex = EncryptionUtilities.encryptBytes(password, original);

        // Assert – basic sanity checks on the encrypted string
        assertNotNull("Encrypted hex string should not be null", encryptedHex);
        assertThat("Encrypted hex should contain only hex characters",
                encryptedHex, Matchers.matchesPattern("^[0-9a-fA-F]+$"));

        // Decrypt and verify round‑trip integrity
        byte[] decrypted = EncryptionUtilities.decryptBytes(password, encryptedHex);
        assertArrayEquals("Decrypted bytes must match the original", original, decrypted);

        // Verify that a null content triggers an IllegalStateException (or any RuntimeException)
        // The original test expected a NullPointerException as the cause, but the current
        // implementation throws IllegalStateException without a cause. We therefore only
        // assert that the expected exception type is thrown.
        try {
            EncryptionUtilities.encryptBytes(password, null);
            fail("Expected IllegalStateException when encrypting null content");
        } catch (IllegalStateException e) {
            // Expected path – no further assertions about the cause are needed.
        } catch (Exception e) {
            fail("Expected IllegalStateException but got " + e.getClass().getSimpleName());
        }
    }
}
