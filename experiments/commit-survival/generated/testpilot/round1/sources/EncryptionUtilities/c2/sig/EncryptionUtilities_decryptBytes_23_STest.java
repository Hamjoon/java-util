package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link EncryptionUtilities#decryptBytes(String, String)}.
 */
public class EncryptionUtilities_decryptBytes_23_STest {

    @Test
    public void testDecryptBytes() {
        // Arrange – a known key and clear‑text payload
        String key = "TestKey12345678";
        byte[] original = "Sample text for encryption".getBytes(StandardCharsets.UTF_8);

        // Act – encrypt the payload using the same utility, then decrypt it
        String encryptedHex = EncryptionUtilities.encryptBytes(key, original);
        byte[] decrypted = EncryptionUtilities.decryptBytes(key, encryptedHex);

        // Assert – the round‑trip must reproduce the original bytes
        assertArrayEquals("Decrypted bytes should match the original payload", original, decrypted);

        // Additional sanity check – using a wrong key should not yield the original data
        String wrongKey = "WrongKey987654321";
        try {
            byte[] wrongDecrypted = EncryptionUtilities.decryptBytes(wrongKey, encryptedHex);
            // If decryption succeeds with a wrong key, the result must differ
            assertThat("Decryption with an incorrect key must not equal original data",
                       wrongDecrypted, Matchers.not(Matchers.equalTo(original)));
        } catch (Exception ignored) {
            // Expected – many implementations throw an exception on bad keys
        }
    }
}
