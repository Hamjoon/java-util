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
        assertEquals("aaf4c61ddcc5e8a2dabede0f3b482cd9aea9434d", helloHash);

        // Known SHA‑1 for an empty byte array
        byte[] emptyBytes = new byte[0];
        String emptyHash = EncryptionUtilities.calculateSHA1Hash(emptyBytes);
        assertEquals("da39a3ee5e6b4b0d3255bfef95601890afd80709", emptyHash);

        // Verify that a null argument results in a NullPointerException
        try {
            EncryptionUtilities.calculateSHA1Hash(null);
            fail("Expected NullPointerException when input is null");
        } catch (NullPointerException expected) {
            // Expected exception
        }
    }
}
