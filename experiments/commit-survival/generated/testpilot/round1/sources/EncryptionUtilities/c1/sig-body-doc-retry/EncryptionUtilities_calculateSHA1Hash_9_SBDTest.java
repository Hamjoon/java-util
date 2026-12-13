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
        // EncryptionUtilities returns the hash in upper‑case hexadecimal
        String expectedHelloHash = "AAF4C61DDCC5E8A2DABED E0F3B482CD9AEA9434D".replace(" ", "");
        String actualHelloHash = EncryptionUtilities.calculateSHA1Hash(helloBytes);
        assertEquals("SHA‑1 hash of \"hello\" does not match", expectedHelloHash, actualHelloHash);

        // Test an empty input (SHA‑1 of zero‑length data)
        byte[] emptyBytes = new byte[0];
        String expectedEmptyHash = "DA39A3EE5E6B4B0D3255BF EF95601890AFD80709".replace(" ", "");
        String actualEmptyHash = EncryptionUtilities.calculateSHA1Hash(emptyBytes);
        assertEquals("SHA‑1 hash of empty byte array does not match", expectedEmptyHash, actualEmptyHash);
    }
}
