package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class EncryptionUtilities_decrypt_22_SBTest {

    @Test
    public void testDecrypt() {
        // AES requires a 16‑byte (128‑bit) key for the default implementation used in EncryptionUtilities.
        String key = "1234567890abcdef";          // 16 characters → 16 bytes
        String originalPlaintext = "JUnitTestString";

        // Produce a hex‑encoded ciphertext using the companion encrypt method.
        String encryptedHex = EncryptionUtilities.encrypt(key, originalPlaintext);

        // Decrypt the hex string back to plain text.
        String decryptedPlaintext = EncryptionUtilities.decrypt(key, encryptedHex);

        // Verify that the decrypted text matches the original input.
        assertEquals("Decrypted text should be identical to the original plaintext",
                     originalPlaintext, decryptedPlaintext);
    }
}
