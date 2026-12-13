package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

public class EncryptionUtilities_calculateSHA1Hash_9_SBTest {

    @Test
    public void testCalculateSHA1Hash() {
        // Known input – verify against the standard SHA‑1 hash (uppercase)
        byte[] data = "The quick brown fox jumps over the lazy dog".getBytes(StandardCharsets.UTF_8);
        String expected = "2FD4E1C67A2D28FCED849EE1BB76E7391B93EB12";
        String actual = EncryptionUtilities.calculateSHA1Hash(data);
        assertEquals("SHA-1 hash of known phrase should match", expected, actual);

        // Empty input – SHA‑1 of an empty byte array is a well‑defined constant (uppercase)
        byte[] empty = new byte[0];
        String expectedEmpty = "DA39A3EE5E6B4B0D3255BFEF95601890AFD80709";
        String actualEmpty = EncryptionUtilities.calculateSHA1Hash(empty);
        assertEquals("SHA-1 hash of empty byte array should match", expectedEmpty, actualEmpty);
    }
}
