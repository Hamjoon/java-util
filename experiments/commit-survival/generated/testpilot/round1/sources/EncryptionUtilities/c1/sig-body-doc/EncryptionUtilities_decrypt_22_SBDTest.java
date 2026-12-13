package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class EncryptionUtilities_decrypt_22_SBDTest {

    @Test
    public void testDecrypt() {
        // A 16‑character key works for AES‑128 (the implementation uses AES internally)
        String key = "0123456789ABCDEF";
        String original = "The quick brown fox jumps over the lazy dog.";

        // Encrypt the original text – the encrypt method returns a HEX string
        String encryptedHex = EncryptionUtilities.encrypt(key, original);

        // Decrypt the HEX string back to plain text
        String decrypted = EncryptionUtilities.decrypt(key, encryptedHex);

        // Verify that the decrypted text matches the original input
        assertEquals("Decrypted text should be identical to the original", original, decrypted);
    }
}
