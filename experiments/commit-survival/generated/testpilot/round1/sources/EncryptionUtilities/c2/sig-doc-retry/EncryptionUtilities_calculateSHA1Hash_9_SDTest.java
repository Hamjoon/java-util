package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link EncryptionUtilities#calculateSHA1Hash(byte[])}.
 */
public class EncryptionUtilities_calculateSHA1Hash_9_SDTest {

    @Test
    public void testCalculateSHA1Hash() {
        // Test known SHA‑1 hash for the string "hello"
        byte[] helloBytes = "hello".getBytes(StandardCharsets.UTF_8);
        String expectedHelloHash = "aaf4c61ddcc5e8a2dabede0f3b482cd9aea9434d";
        String actualHelloHash = EncryptionUtilities.calculateSHA1Hash(helloBytes);
        // Compare case‑insensitively because the implementation may return upper‑case hex
        assertEquals("SHA‑1 hash of \"hello\" did not match",
                expectedHelloHash.toLowerCase(),
                actualHelloHash.toLowerCase());

        // Test SHA‑1 hash for an empty byte array (empty string)
        byte[] emptyBytes = new byte[0];
        String expectedEmptyHash = "da39a3ee5e6b4b0d3255bfef95601890afd80709";
        String actualEmptyHash = EncryptionUtilities.calculateSHA1Hash(emptyBytes);
        assertEquals("SHA‑1 hash of empty input did not match",
                expectedEmptyHash.toLowerCase(),
                actualEmptyHash.toLowerCase());
    }
}
