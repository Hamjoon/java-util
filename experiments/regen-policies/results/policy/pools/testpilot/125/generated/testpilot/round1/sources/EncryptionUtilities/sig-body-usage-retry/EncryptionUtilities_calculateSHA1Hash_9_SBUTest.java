package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

public class EncryptionUtilities_calculateSHA1Hash_9_SBUTest {

    @Test
    public void testCalculateSHA1Hash() {
        // Test SHA‑1 of an empty byte array
        byte[] empty = new byte[0];
        String emptyHash = EncryptionUtilities.calculateSHA1Hash(empty);
        // Normalize to lower‑case to avoid case‑sensitivity issues
        assertEquals("da39a3ee5e6b4b0d3255bfef95601890afd80709", emptyHash.toLowerCase());

        // Test SHA‑1 of the string "abc"
        byte[] abc = "abc".getBytes(StandardCharsets.UTF_8);
        String abcHash = EncryptionUtilities.calculateSHA1Hash(abc);
        // Normalize to lower‑case to avoid case‑sensitivity issues
        assertEquals("a9993e364706816aba3e25717850c26c9cd0d89d", abcHash.toLowerCase());
    }
}
