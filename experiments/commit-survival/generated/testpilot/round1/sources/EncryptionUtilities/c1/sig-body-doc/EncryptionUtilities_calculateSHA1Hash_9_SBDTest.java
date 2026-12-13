package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link EncryptionUtilities#calculateSHA1Hash(byte[])}.
 */
public class EncryptionUtilities_calculateSHA1Hash_9_SBDTest {

    @Test
    public void testCalculateSHA1Hash() {
        // Test a non‑empty input
        byte[] helloBytes = "hello".getBytes(StandardCharsets.UTF_8);
        String expectedHelloHash = "aaf4c61ddcc5e8a2dabede0f3b482cd9aea9434d";
        String actualHelloHash = EncryptionUtilities.calculateSHA1Hash(helloBytes);
        assertEquals("SHA‑1 hash of \"hello\" does not match", expectedHelloHash, actualHelloHash);

        // Test an empty input (SHA‑1 of zero‑length data)
        byte[] emptyBytes = new byte[0];
        String expectedEmptyHash = "da39a3ee5e6b4b0d3255bfef95601890afd80709";
        String actualEmptyHash = EncryptionUtilities.calculateSHA1Hash(emptyBytes);
        assertEquals("SHA‑1 hash of empty byte array does not match", expectedEmptyHash, actualEmptyHash);
    }
}
