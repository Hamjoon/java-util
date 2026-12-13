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
        // SHA‑256 of "test" (uppercase hex, matching the implementation)
        assertEquals("9F86D081884C7D659A2FEAA0C55AD015A3BF4F1B2B0B822CD15D6C15B0F00A08", hash);

        // Test the empty byte array (SHA‑256 of zero‑length input)
        byte[] empty = new byte[0];
        String emptyHash = EncryptionUtilities.calculateSHA256Hash(empty);
        assertEquals("E3B0C44298FC1C149AFBF4C8996FB92427AE41E4649B934CA495991B7852B855", emptyHash);

        // Test that a null argument results in a NullPointerException
        try {
            EncryptionUtilities.calculateSHA256Hash(null);
            fail("Expected NullPointerException when input byte array is null");
        } catch (NullPointerException expected) {
            // Expected exception – test passes
        }
    }
}
