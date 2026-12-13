package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

public class EncryptionUtilities_calculateSHA1Hash_9_SBDTest {

    @Test
    public void testCalculateSHA1Hash() {
        // Known SHA‑1 for the string "hello"
        byte[] helloBytes = "hello".getBytes(StandardCharsets.UTF_8);
        String helloHash = EncryptionUtilities.calculateSHA1Hash(helloBytes);
        // EncryptionUtilities returns the hash in upper‑case hexadecimal
        assertEquals("AAF4C61DDCC5E8A2DABED E0F3B482CD9AEA9434D".replaceAll(" ", ""), helloHash);

        // Known SHA‑1 for an empty byte array
        byte[] emptyBytes = new byte[0];
        String emptyHash = EncryptionUtilities.calculateSHA1Hash(emptyBytes);
        assertEquals("DA39A3EE5E6B4B0D3255BF EF95601890AFD80709".replaceAll(" ", ""), emptyHash);

        // Verify that a null argument results in a NullPointerException
        try {
            EncryptionUtilities.calculateSHA1Hash(null);
            fail("Expected NullPointerException when input is null");
        } catch (NullPointerException expected) {
            // Expected exception
        }
    }
}
