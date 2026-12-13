package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

public class EncryptionUtilities_calculateSHA1Hash_9_SBTest {

    @Test
    public void testCalculateSHA1Hash() {
        // Known input – verify against the standard SHA‑1 hash
        byte[] data = "The quick brown fox jumps over the lazy dog".getBytes(StandardCharsets.UTF_8);
        String expectedHash = "2fd4e1c67a2d28fced849ee1bb76e7391b93eb12";
        String actualHash = EncryptionUtilities.calculateSHA1Hash(data);
        assertEquals("SHA‑1 hash of typical string did not match", expectedHash, actualHash);

        // Empty array – SHA‑1 of empty string is a well‑known constant
        byte[] empty = new byte[0];
        String expectedEmptyHash = "da39a3ee5e6b4b0d3255bfef95601890afd80709";
        assertEquals("SHA‑1 hash of empty array did not match", expectedEmptyHash,
                EncryptionUtilities.calculateSHA1Hash(empty));

        // Null input – the utility should throw a NullPointerException
        try {
            EncryptionUtilities.calculateSHA1Hash(null);
            fail("Expected NullPointerException when input byte array is null");
        } catch (NullPointerException ignored) {
            // Expected behavior
        }
    }
}
