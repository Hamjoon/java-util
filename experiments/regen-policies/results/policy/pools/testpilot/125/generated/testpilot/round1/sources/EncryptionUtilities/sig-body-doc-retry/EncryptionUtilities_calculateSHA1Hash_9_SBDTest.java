package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

public class EncryptionUtilities_calculateSHA1Hash_9_SBDTest {

    @Test
    public void testCalculateSHA1Hash() {
        // Test a known non‑empty input
        byte[] helloBytes = "hello".getBytes(StandardCharsets.UTF_8);
        // EncryptionUtilities returns the hash in upper‑case hexadecimal
        String expectedHelloHash = "AAF4C61DDCC5E8A2DABEDE0F3B482CD9AEA9434D";
        String actualHelloHash = EncryptionUtilities.calculateSHA1Hash(helloBytes);
        assertEquals("SHA‑1 hash of \"hello\" should match the known value", expectedHelloHash, actualHelloHash);

        // Test empty input (SHA‑1 of zero‑length data)
        byte[] emptyBytes = new byte[0];
        String expectedEmptyHash = "DA39A3EE5E6B4B0D3255BFEF95601890AFD80709";
        String actualEmptyHash = EncryptionUtilities.calculateSHA1Hash(emptyBytes);
        assertEquals("SHA‑1 hash of empty array should match the known value", expectedEmptyHash, actualEmptyHash);

        // Test null input (should return null)
        assertNull("SHA‑1 hash of null should be null", EncryptionUtilities.calculateSHA1Hash(null));
    }
}
