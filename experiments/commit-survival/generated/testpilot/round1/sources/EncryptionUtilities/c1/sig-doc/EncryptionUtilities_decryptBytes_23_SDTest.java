package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.nio.charset.StandardCharsets;

public class EncryptionUtilities_decryptBytes_23_SDTest {

    @Test
    public void testDecryptBytes() {
        // Arrange – known key and clear‑text data
        String key = "testKey123";
        byte[] original = "Sample text for encryption".getBytes(StandardCharsets.UTF_8);

        // Act – encrypt the data to a hex string, then decrypt it back
        String encryptedHex = EncryptionUtilities.encryptBytes(key, original);
        assertNotNull("Encryption should produce a non‑null hex string", encryptedHex);

        byte[] decrypted = EncryptionUtilities.decryptBytes(key, encryptedHex);

        // Assert – the decrypted bytes must match the original bytes
        assertArrayEquals("Decrypted bytes must equal the original bytes", original, decrypted);

        // Additional sanity check – using a wrong key must not yield the original bytes
        byte[] wrongDecrypted = EncryptionUtilities.decryptBytes("wrongKey", encryptedHex);
        assertThat("Decryption with an incorrect key should not match original",
                wrongDecrypted, Matchers.not(Matchers.equalTo(original)));
    }
}
