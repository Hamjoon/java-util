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
        assertEquals("aaf4c61ddcc5e8a2dabede0f3b482cd9aea9434d", helloHash);

        // Test empty array – SHA‑1 of zero‑length input is a known constant
        byte[] empty = new byte[0];
        String emptyHash = EncryptionUtilities.calculateSHA1Hash(empty);
        assertEquals("da39a3ee5e6b4b0d3255bfef95601890afd80709", emptyHash);

        // Test null input – should return null per contract
        assertNull(EncryptionUtilities.calculateSHA1Hash(null));

        // Additional sanity check: the hash should be a 40‑character hexadecimal string
        assertThat(helloHash, Matchers.matchesPattern("^[0-9a-f]{40}$"));
        assertThat(emptyHash, Matchers.matchesPattern("^[0-9a-f]{40}$"));
    }
}
