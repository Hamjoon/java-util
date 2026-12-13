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
        // EncryptionUtilities returns the hash in upper‑case hexadecimal
        String expectedHash = "2FD4E1C67A2D28FCED849EE1BB76E7391B93EB12";
        String actualHash = EncryptionUtilities.calculateSHA1Hash(data);
        assertEquals("SHA‑1 hash of the classic pangram should match", expectedHash, actualHash);

        // Test the empty byte array (SHA‑1 of empty string)
        byte[] empty = new byte[0];
        String expectedEmptyHash = "DA39A3EE5E6B4B0D3255BFEF95601890AFD80709";
        String actualEmptyHash = EncryptionUtilities.calculateSHA1Hash(empty);
        assertEquals("SHA‑1 hash of an empty byte array should match", expectedEmptyHash, actualEmptyHash);
    }
}
