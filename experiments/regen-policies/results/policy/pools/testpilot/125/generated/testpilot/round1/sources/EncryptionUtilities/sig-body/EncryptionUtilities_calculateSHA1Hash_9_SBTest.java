package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

public class EncryptionUtilities_calculateSHA1Hash_9_SBTest {

    @Test
    public void testCalculateSHA1Hash() {
        // Known input – verify against the standard SHA‑1 hash
        byte[] data = "The quick brown fox jumps over the lazy dog".getBytes(StandardCharsets.UTF_8);
        String expected = "2fd4e1c67a2d28fced849ee1bb76e7391b93eb12";
        String actual = EncryptionUtilities.calculateSHA1Hash(data);
        assertEquals("SHA-1 hash of known phrase should match", expected, actual);

        // Empty input – SHA‑1 of an empty byte array is a well‑defined constant
        byte[] empty = new byte[0];
        String expectedEmpty = "da39a3ee5e6b4b0d3255bfef95601890afd80709";
        String actualEmpty = EncryptionUtilities.calculateSHA1Hash(empty);
        assertEquals("SHA-1 hash of empty byte array should match", expectedEmpty, actualEmpty);
    }
}
