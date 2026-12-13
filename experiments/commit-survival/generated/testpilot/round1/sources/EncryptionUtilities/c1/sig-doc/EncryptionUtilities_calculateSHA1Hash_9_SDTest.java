package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

public class EncryptionUtilities_calculateSHA1Hash_9_SDTest {

    @Test
    public void testCalculateSHA1Hash() {
        // Test a known non‑empty string
        byte[] data = "The quick brown fox jumps over the lazy dog".getBytes(StandardCharsets.UTF_8);
        String expectedHash = "2fd4e1c67a2d28fced849ee1bb76e7391b93eb12";
        String actualHash = EncryptionUtilities.calculateSHA1Hash(data);
        assertEquals("SHA‑1 hash of the classic pangram should match", expectedHash, actualHash);

        // Test the empty byte array (SHA‑1 of empty string)
        byte[] empty = new byte[0];
        String expectedEmptyHash = "da39a3ee5e6b4b0d3255bfef95601890afd80709";
        String actualEmptyHash = EncryptionUtilities.calculateSHA1Hash(empty);
        assertEquals("SHA‑1 hash of an empty byte array should match", expectedEmptyHash, actualEmptyHash);
    }
}
