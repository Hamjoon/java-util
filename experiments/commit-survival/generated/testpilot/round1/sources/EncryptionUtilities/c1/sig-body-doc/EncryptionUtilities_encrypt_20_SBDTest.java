package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class EncryptionUtilities_encrypt_20_SBDTest {

    @Test
    public void testEncrypt() {
        // Arrange
        String key = "mySecretKey12345";
        String content = "Hello World!";
        String otherContent = "Goodbye!";

        // Act
        String encrypted1 = EncryptionUtilities.encrypt(key, content);
        String encrypted2 = EncryptionUtilities.encrypt(key, content);
        String encryptedOther = EncryptionUtilities.encrypt(key, otherContent);

        // Assert
        // Result should never be null
        assertNotNull("Encryption result should not be null", encrypted1);

        // Encryption should be deterministic for the same key/content pair
        assertEquals("Encrypting the same data twice should yield the same result",
                     encrypted1, encrypted2);

        // The result should be a valid hex string (only 0‑9, a‑f, A‑F characters)
        assertTrue("Encrypted string should be hex encoded",
                   encrypted1.matches("^[0-9A-Fa-f]+$"));

        // Different content should produce a different ciphertext
        assertNotEquals("Different content should produce a different encrypted value",
                        encrypted1, encryptedOther);
    }
}
