package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class EncryptionUtilities_decrypt_22_SBDUTest {

    @Test
    public void testDecrypt() {
        // Arrange
        String key = "mySecretKey12345";
        String original = "Sensitive information!";

        // Act – encrypt the original text
        String encrypted = EncryptionUtilities.encrypt(key, original);

        // Assert – encrypted value should be non‑null and not equal to the original
        assertNotNull("Encrypted string should not be null", encrypted);
        assertThat("Encrypted string should differ from original", encrypted, Matchers.not(Matchers.equalTo(original)));

        // Act – decrypt with the correct key
        String decrypted = EncryptionUtilities.decrypt(key, encrypted);

        // Assert – decryption should yield the original text
        assertEquals("Decrypted text should match the original", original, decrypted);

        // Act & Assert – decryption with a wrong key must throw IllegalStateException
        try {
            EncryptionUtilities.decrypt("wrongKey", encrypted);
            fail("Expected IllegalStateException when decrypting with an incorrect key");
        } catch (IllegalStateException e) {
            // Expected exception
        }

        // Act & Assert – decryption of malformed hex should also throw IllegalStateException
        try {
            EncryptionUtilities.decrypt(key, "ZZZZ");
            fail("Expected IllegalStateException when decrypting malformed hex string");
        } catch (IllegalStateException e) {
            // Expected exception
        }
    }
}
