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
        // Expected SHA‑1 hash of "hello" in UPPER‑CASE (matches the method's output)
        String expectedHelloHash = "AAF4C61DDCC5E8A2DABEDE0F3B482CD9AEA9434D";
        String actualHelloHash = EncryptionUtilities.calculateSHA1Hash(helloBytes);
        assertEquals("SHA‑1 hash of \"hello\" should match known value", expectedHelloHash, actualHelloHash);

        // 2. Empty byte array – SHA‑1 of empty string is well‑known
        byte[] emptyBytes = new byte[0];
        // Expected SHA‑1 hash of empty input in UPPER‑CASE
        String expectedEmptyHash = "DA39A3EE5E6B4B0D3255BFEF95601890AFD80709";
        String actualEmptyHash = EncryptionUtilities.calculateSHA1Hash(emptyBytes);
        assertEquals("SHA‑1 hash of empty array should match known value", expectedEmptyHash, actualEmptyHash);

        // 3. Null input – method should return null
        assertNull("SHA‑1 hash of null should be null", EncryptionUtilities.calculateSHA1Hash(null));
    }
}
