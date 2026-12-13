package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

public class EncryptionUtilities_decryptBytes_23_STest {

    @Test
    public void testDecryptBytes() throws Exception {
        // Arrange
        String key = "TestKey12345678"; // 16‑character key suitable for AES
        byte[] original = "The quick brown fox jumps over the lazy dog".getBytes(StandardCharsets.UTF_8);

        // Act: encrypt the original bytes, turn the result into a hex string, then decrypt it
        byte[] encrypted = EncryptionUtilities.encryptBytes(key, original);
        String hex = EncryptionUtilities.bytesToHex(encrypted);
        byte[] decrypted = EncryptionUtilities.decryptBytes(key, hex);

        // Assert: the decrypted bytes must be identical to the original plaintext
        assertArrayEquals("Decrypted bytes should match the original plaintext", original, decrypted);

        // Additional sanity check: using a wrong key must not reproduce the original data
        byte[] wrongDecrypted = EncryptionUtilities.decryptBytes("WrongKey1234567", hex);
        assertFalse("Decryption with an incorrect key must not equal the original",
                Arrays.equals(original, wrongDecrypted));
    }
}
