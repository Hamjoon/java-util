package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class EncryptionUtilities_calculateSHA1Hash_9_SBUTest {

    @Test
    public void testCalculateSHA1Hash() {
        // Known SHA‑1 hash for the string "hello"
        byte[] helloBytes = "hello".getBytes(java.nio.charset.StandardCharsets.UTF_8);
        String expectedHelloHash = "aaf4c61ddcc5e8a2dabede0f3b482cd9aea9434d";
        assertEquals(expectedHelloHash, EncryptionUtilities.calculateSHA1Hash(helloBytes));

        // SHA‑1 hash for an empty byte array
        byte[] empty = new byte[0];
        String expectedEmptyHash = "da39a3ee5e6b4b0d3255bfef95601890afd80709";
        assertEquals(expectedEmptyHash, EncryptionUtilities.calculateSHA1Hash(empty));
    }
}
