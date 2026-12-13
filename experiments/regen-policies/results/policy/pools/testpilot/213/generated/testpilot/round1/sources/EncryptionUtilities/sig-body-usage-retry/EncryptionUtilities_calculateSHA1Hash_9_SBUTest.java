package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class EncryptionUtilities_calculateSHA1Hash_9_SBUTest {

    @Test
    public void testCalculateSHA1Hash() {
        // Known SHA‑1 hash for the string "hello"
        byte[] helloBytes = "hello".getBytes(java.nio.charset.StandardCharsets.UTF_8);
        // Expected hash in uppercase to match the implementation's output
        String expectedHelloHash = "AAF4C61DDCC5E8A2DABEDE0F3B482CD9AEA9434D";
        assertEquals(expectedHelloHash, EncryptionUtilities.calculateSHA1Hash(helloBytes));

        // SHA‑1 hash for an empty byte array
        byte[] empty = new byte[0];
        // Expected hash in uppercase
        String expectedEmptyHash = "DA39A3EE5E6B4B0D3255BFEF95601890AFD80709";
        assertEquals(expectedEmptyHash, EncryptionUtilities.calculateSHA1Hash(empty));
    }
}
