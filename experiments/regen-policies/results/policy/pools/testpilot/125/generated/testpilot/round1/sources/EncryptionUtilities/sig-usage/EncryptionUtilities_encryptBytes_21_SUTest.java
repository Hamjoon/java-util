package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class EncryptionUtilities_encryptBytes_21_SUTest {

    @Test
    public void testEncryptBytes() {
        String key = "password";
        String otherKey = "different";
        byte[] original = new byte[] {0, 1, 2, 3, 4, 5, 6, 7, 8, 9, (byte)255};

        // encrypt with the primary key
        String encryptedHex = EncryptionUtilities.encryptBytes(key, original);
        assertNotNull("Encrypted hex should not be null", encryptedHex);
        assertFalse("Encrypted hex should not be empty", encryptedHex.isEmpty());

        // round‑trip: decrypt and verify we get the original bytes back
        byte[] decrypted = EncryptionUtilities.decryptBytes(key, encryptedHex);
        assertArrayEquals("Decrypted bytes must match the original", original, decrypted);

        // encrypt with a different key – the ciphertext must be different
        String encryptedHexOther = EncryptionUtilities.encryptBytes(otherKey, original);
        assertNotEquals("Ciphertext with a different key should differ", encryptedHex, encryptedHexOther);

        // attempting to decrypt with the wrong key should not yield the original data
        try {
            byte[] wrong = EncryptionUtilities.decryptBytes(otherKey, encryptedHex);
            // If no exception is thrown, the result must not equal the original
            assertFalse("Decryption with wrong key should not equal original",
                    java.util.Arrays.equals(original, wrong));
        } catch (Exception ignored) {
            // Some implementations throw an exception for an invalid key; this is acceptable.
        }
    }
}
