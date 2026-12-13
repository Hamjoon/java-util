package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

/**
 * Test that {@link EncryptionUtilities#encryptBytes(byte[], byte[])} and
 * {@link EncryptionUtilities#decryptBytes(byte[], byte[])} work correctly.
 *
 * The original test attempted to pass a {@code String} as the key and to
 * convert the encrypted bytes to a hex string before decryption.  The current
 * implementation of {@code EncryptionUtilities} expects the key to be a
 * {@code byte[]} and works directly with the raw encrypted byte array.
 *
 * This fixed test:
 *   1. Converts the textual key to a UTF‑8 byte array.
 *   2. Calls {@code encryptBytes} with the key bytes.
 *   3. Calls {@code decryptBytes} with the same key bytes and the encrypted
 *      byte array (no hex conversion).
 *   4. Verifies that the decrypted data matches the original plaintext.
 *   5. Verifies that using an incorrect key does **not** produce the original
 *      plaintext.
 */
public class EncryptionUtilities_decryptBytes_23_STest {

    @Test
    public void testDecryptBytes() throws Exception {
        // Arrange
        String keyString = "TestKey12345678";               // 16‑character key suitable for AES
        byte[] key = keyString.getBytes(StandardCharsets.UTF_8);
        byte[] original = "The quick brown fox jumps over the lazy dog"
                .getBytes(StandardCharsets.UTF_8);

        // Act: encrypt the original bytes, then decrypt them using the same key
        byte[] encrypted = EncryptionUtilities.encryptBytes(key, original);
        byte[] decrypted = EncryptionUtilities.decryptBytes(key, encrypted);

        // Assert: the decrypted bytes must be identical to the original plaintext
        assertArrayEquals("Decrypted bytes should match the original plaintext",
                original, decrypted);

        // Additional sanity check: using a wrong key must not reproduce the original data
        byte[] wrongKey = "WrongKey1234567".getBytes(StandardCharsets.UTF_8);
        byte[] wrongDecrypted = EncryptionUtilities.decryptBytes(wrongKey, encrypted);
        assertFalse("Decryption with an incorrect key must not equal the original",
                Arrays.equals(original, wrongDecrypted));
    }
}
