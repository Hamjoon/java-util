package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link EncryptionUtilities#calculateSHA1Hash(byte[])}.
 */
public class EncryptionUtilities_calculateSHA1Hash_9_SDUTest {

    @Test
    public void testCalculateSHA1Hash() {
        // 1. Normal non‑empty input
        byte[] helloBytes = "hello".getBytes(StandardCharsets.UTF_8);
        String expectedHelloHash = "aaf4c61ddcc5e8a2dabede0f3b482cd9aea9434d";
        String actualHelloHash = EncryptionUtilities.calculateSHA1Hash(helloBytes);
        assertEquals("SHA‑1 hash of \"hello\" should match known value", expectedHelloHash, actualHelloHash);

        // 2. Empty byte array – SHA‑1 of empty string is well‑known
        byte[] emptyBytes = new byte[0];
        String expectedEmptyHash = "da39a3ee5e6b4b0d3255bfef95601890afd80709";
        String actualEmptyHash = EncryptionUtilities.calculateSHA1Hash(emptyBytes);
        assertEquals("SHA‑1 hash of empty array should match known value", expectedEmptyHash, actualEmptyHash);

        // 3. Null input – method should return null
        assertNull("SHA‑1 hash of null should be null", EncryptionUtilities.calculateSHA1Hash(null));
    }
}
