package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.nio.charset.StandardCharsets;

public class EncryptionUtilities_decryptBytes_23_SBTest {

    @Test
    public void testDecryptBytes() {
        // Arrange – a known key and plaintext
        String key = "TestKey12345678";
        byte[] original = "Hello EncryptionUtilities!".getBytes(StandardCharsets.UTF_8);

        // Act – encrypt the plaintext to obtain a hex string, then decrypt it back
        String encryptedHex = EncryptionUtilities.encryptBytes(key, original);
        byte[] decrypted = EncryptionUtilities.decryptBytes(key, encryptedHex);

        // Assert – the decrypted bytes must match the original plaintext
        assertArrayEquals("Decrypted bytes should equal the original data", original, decrypted);

        // Additional check – using an incorrect key must result in an IllegalStateException
        try {
            EncryptionUtilities.decryptBytes("WrongKey987654321", encryptedHex);
            fail("Expected IllegalStateException when decrypting with an incorrect key");
        } catch (IllegalStateException e) {
            // Verify that the exception message contains the expected text
            assertThat(e.getMessage(), Matchers.containsString("Error occurred decrypting data"));
        }
    }
}
