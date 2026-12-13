package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

public class EncryptionUtilities_calculateSHA256Hash_11_SBTest {

    @Test
    public void testCalculateSHA256Hash() {
        // Test a known non‑empty input
        byte[] data = "test".getBytes(StandardCharsets.UTF_8);
        String hash = EncryptionUtilities.calculateSHA256Hash(data);
        // SHA‑256 of "test" (lower‑case hex)
        assertEquals("9f86d081884c7d659a2feaa0c55ad015a3bf4f1b2b0b822cd15d6c15b0f00a08", hash);

        // Test the empty byte array (SHA‑256 of zero‑length input)
        byte[] empty = new byte[0];
        String emptyHash = EncryptionUtilities.calculateSHA256Hash(empty);
        assertEquals("e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855", emptyHash);

        // Test that a null argument results in a NullPointerException
        try {
            EncryptionUtilities.calculateSHA256Hash(null);
            fail("Expected NullPointerException when input byte array is null");
        } catch (NullPointerException expected) {
            // Expected exception – test passes
        }
    }
}
