package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

public class EncryptionUtilities_calculateSHA1Hash_9_SBTest {

    @Test
    public void testCalculateSHA1Hash() {
        // Known input – verify against the standard SHA‑1 hash (uppercase, as the utility returns uppercase)
        byte[] data = "The quick brown fox jumps over the lazy dog".getBytes(StandardCharsets.UTF_8);
        String expectedHash = "2FD4E1C67A2D28FCED849EE1BB76E7391B93EB12";
        String actualHash = EncryptionUtilities.calculateSHA1Hash(data);
        assertEquals("SHA‑1 hash of typical string did not match", expectedHash, actualHash);

        // Empty array – SHA‑1 of empty string is a well‑known constant (uppercase)
        byte[] empty = new byte[0];
        String expectedEmptyHash = "DA39A3EE5E6B4B0D3255BFEEF95601890AFD80709";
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
