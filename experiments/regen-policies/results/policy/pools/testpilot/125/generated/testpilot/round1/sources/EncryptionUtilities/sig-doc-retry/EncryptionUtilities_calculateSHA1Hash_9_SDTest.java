package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class EncryptionUtilities_calculateSHA1Hash_9_SDTest {

    @Test
    public void testCalculateSHA1Hash() {
        // Test a typical non‑empty input
        byte[] helloBytes = "hello".getBytes();
        String helloHash = EncryptionUtilities.calculateSHA1Hash(helloBytes);
        // Expected SHA‑1 hash in upper‑case (matches the implementation's output)
        assertEquals("AAF4C61DDCC5E8A2DABEDE0F3B482CD9AEA9434D", helloHash);

        // Test empty array – SHA‑1 of zero‑length input is a known constant
        byte[] empty = new byte[0];
        String emptyHash = EncryptionUtilities.calculateSHA1Hash(empty);
        assertEquals("DA39A3EE5E6B4B0D3255BFEF95601890AFD80709", emptyHash);

        // Test null input – should return null per contract
        assertNull(EncryptionUtilities.calculateSHA1Hash(null));

        // Additional sanity check: the hash should be a 40‑character hexadecimal string (upper‑case)
        assertThat(helloHash, Matchers.matchesPattern("^[0-9A-F]{40}$"));
        assertThat(emptyHash, Matchers.matchesPattern("^[0-9A-F]{40}$"));
    }
}
