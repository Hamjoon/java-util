package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

public class EncryptionUtilities_calculateSHA1Hash_9_SDUTest {

    @Test
    public void testCalculateSHA1Hash() {
        // 1. Normal non‑empty input
        byte[] helloBytes = "hello".getBytes(StandardCharsets.UTF_8);
        String helloHash = EncryptionUtilities.calculateSHA1Hash(helloBytes);
        assertEquals("aaf4c61ddcc5e8a2dabede0f3b482cd9aea9434d", helloHash);

        // 2. Empty array – SHA‑1 of zero‑length input is a known constant
        byte[] empty = new byte[0];
        String emptyHash = EncryptionUtilities.calculateSHA1Hash(empty);
        assertEquals("da39a3ee5e6b4b0d3255bfef95601890afd80709", emptyHash);

        // 3. Null input should return null (as documented)
        assertNull(EncryptionUtilities.calculateSHA1Hash(null));
    }
}
