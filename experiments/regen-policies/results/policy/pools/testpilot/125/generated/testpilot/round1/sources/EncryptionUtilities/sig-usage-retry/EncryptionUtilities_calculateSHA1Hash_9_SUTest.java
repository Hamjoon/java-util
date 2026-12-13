package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

public class EncryptionUtilities_calculateSHA1Hash_9_SUTest {

    @Test
    public void testCalculateSHA1Hash() {
        // Test known SHA‑1 hash for the string "hello"
        byte[] helloBytes = "hello".getBytes(StandardCharsets.UTF_8);
        String expectedHelloHash = "AAF4C61DDCC5E8A2DABEDE0F3B482CD9AEA9434D";
        String actualHelloHash = EncryptionUtilities.calculateSHA1Hash(helloBytes);
        assertEquals("SHA‑1 hash of \"hello\" should match the known value", expectedHelloHash, actualHelloHash);

        // Test known SHA‑1 hash for an empty byte array
        byte[] emptyBytes = new byte[0];
        String expectedEmptyHash = "DA39A3EE5E6B4B0D3255BFEF95601890AFD80709";
        String actualEmptyHash = EncryptionUtilities.calculateSHA1Hash(emptyBytes);
        assertEquals("SHA‑1 hash of empty array should match the known value", expectedEmptyHash, actualEmptyHash);
    }
}
